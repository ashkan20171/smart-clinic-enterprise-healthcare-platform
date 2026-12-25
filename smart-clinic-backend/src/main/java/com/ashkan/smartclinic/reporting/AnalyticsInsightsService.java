package com.ashkan.smartclinic.reporting;

import com.ashkan.smartclinic.appointment.Appointment;
import com.ashkan.smartclinic.appointment.AppointmentRepository;
import com.ashkan.smartclinic.auth.TenantAccessService;
import com.ashkan.smartclinic.pharmacy.Medicine;
import com.ashkan.smartclinic.pharmacy.MedicineRepository;
import com.ashkan.smartclinic.pharmacy.StockMovement;
import com.ashkan.smartclinic.pharmacy.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/** Operational forecasting only. This service does not make clinical or patient-level predictions. */
@Service
@Transactional(readOnly = true)
public class AnalyticsInsightsService {
    private final TenantAccessService tenants;
    private final AppointmentRepository appointments;
    private final MedicineRepository medicines;
    private final StockMovementRepository movements;

    public AnalyticsInsightsService(TenantAccessService tenants, AppointmentRepository appointments,
            MedicineRepository medicines, StockMovementRepository movements) {
        this.tenants = tenants; this.appointments = appointments; this.medicines = medicines; this.movements = movements;
    }

    public Map<String,Object> insights(String username, LocalDate requestedDate) {
        LocalDate today = requestedDate == null ? LocalDate.now(ZoneOffset.UTC) : requestedDate;
        Long branchId = tenants.branchId(username);
        LocalDateTime from = today.minusWeeks(12).with(DayOfWeek.MONDAY).atStartOfDay();
        LocalDateTime to = today.plusDays(1).atStartOfDay();
        List<Appointment> history = branchId == null
                ? appointments.findByStartAtBetween(from, to)
                : appointments.findByPatient_BranchIdAndStartAtBetweenOrderByStartAtAsc(branchId, from, to);
        Map<LocalDate,Long> weekly = history.stream().collect(Collectors.groupingBy(
                a -> a.getStartAt().toLocalDate().with(DayOfWeek.MONDAY), TreeMap::new, Collectors.counting()));
        List<Map<String,Object>> weeklyHistory = new ArrayList<>();
        LocalDate week = today.with(DayOfWeek.MONDAY).minusWeeks(11);
        for (int i=0;i<12;i++) {
            LocalDate key=week.plusWeeks(i);
            weeklyHistory.add(Map.of("weekStart",key,"appointments",weekly.getOrDefault(key,0L)));
        }
        List<Long> samples=weeklyHistory.stream().map(x -> ((Number)x.get("appointments")).longValue()).toList();
        double avg = samples.stream().mapToLong(Long::longValue).average().orElse(0);
        double firstHalf = samples.subList(0,6).stream().mapToLong(Long::longValue).average().orElse(0);
        double secondHalf = samples.subList(6,12).stream().mapToLong(Long::longValue).average().orElse(0);
        double trend = firstHalf == 0 ? (secondHalf == 0 ? 0 : 100) : ((secondHalf-firstHalf)/firstHalf)*100;
        double slope = linearSlope(samples);
        List<Map<String,Object>> forecast = new ArrayList<>();
        for(int i=1;i<=4;i++) forecast.add(Map.of("weekStart",today.with(DayOfWeek.MONDAY).plusWeeks(i),
                "expectedAppointments",Math.max(0,Math.round(avg+slope*(11+i))),"method","12-week linear trend"));

        List<Medicine> stock = branchId == null ? medicines.findAllByOrderByNameAsc() : medicines.findByBranchIdOrderByNameAsc(branchId);
        Instant movementSince=today.minusDays(30).atStartOfDay().toInstant(ZoneOffset.UTC);
        List<StockMovement> recent = branchId == null ? movements.findByCreatedAtAfterOrderByCreatedAtAsc(movementSince)
                : movements.findByMedicineBranchIdAndCreatedAtAfterOrderByCreatedAtAsc(branchId,movementSince);
        Map<Long,Integer> consumed = new HashMap<>();
        for(StockMovement movement:recent) if("OUT".equalsIgnoreCase(movement.getMovementType()))
            consumed.merge(movement.getMedicine().getId(),movement.getQuantity(),Integer::sum);
        List<Map<String,Object>> inventorySignals=new ArrayList<>();
        for(Medicine medicine:stock) {
            if(!medicine.isActive()) continue;
            int used=consumed.getOrDefault(medicine.getId(),0);
            double daily=used/30.0;
            Double daysLeft=daily>0 ? medicine.getQuantity()/daily : null;
            if(medicine.getQuantity()<=medicine.getReorderLevel() || (daysLeft!=null && daysLeft<=30)) {
                Map<String,Object> item=new LinkedHashMap<>(); item.put("medicineId",medicine.getId()); item.put("medicineName",medicine.getName());
                item.put("quantity",medicine.getQuantity()); item.put("reorderLevel",medicine.getReorderLevel());
                item.put("consumedLast30Days",used); item.put("estimatedDaysRemaining",daysLeft==null?null:Math.round(daysLeft));
                item.put("suggestedOrderQuantity",Math.max(0,(int)Math.ceil(daily*30)-medicine.getQuantity()));
                item.put("signal",medicine.getQuantity()<=medicine.getReorderLevel()?"REORDER_LEVEL":"PROJECTED_LOW_STOCK");
                inventorySignals.add(item);
            }
        }
        inventorySignals.sort(Comparator.comparing((Map<String,Object> x) -> x.get("estimatedDaysRemaining") == null ? Double.MAX_VALUE : ((Number)x.get("estimatedDaysRemaining")).doubleValue()));
        List<Map<String,Object>> recommendations=new ArrayList<>();
        long weeksWithAppointments = weeklyHistory.stream().filter(x -> ((Number)x.get("appointments")).longValue() > 0).count();
        if(history.size()<12) recommendations.add(Map.of("severity","INFO","title","داده تاریخی محدود","detail","برای پیش‌بینی قابل اتکاتر، حداقل ۱۲ هفته داده عملیاتی پیوسته جمع‌آوری شود."));
        if(trend>=10) recommendations.add(Map.of("severity","INFO","title","روند افزایشی تقاضا","detail","میانگین نوبت‌های ۶ هفته اخیر نسبت به ۶ هفته قبل افزایش داشته است؛ ظرفیت پذیرش را بررسی کنید."));
        else if(trend<=-10) recommendations.add(Map.of("severity","INFO","title","روند کاهشی نوبت‌ها","detail","میانگین نوبت‌های ۶ هفته اخیر کاهش داشته است؛ علت‌های عملیاتی را بررسی کنید."));
        if(!inventorySignals.isEmpty()) recommendations.add(Map.of("severity","WARNING","title","نیاز به بازبینی موجودی","detail",inventorySignals.size()+" قلم دارو به حد سفارش یا موجودی پیش‌بینی‌شده پایین نزدیک شده‌اند."));
        if(recommendations.isEmpty()) recommendations.add(Map.of("severity","SUCCESS","title","هشدار عملیاتی مهمی شناسایی نشد","detail","بر اساس داده‌های فعلی، شاخص‌های بررسی‌شده نیازمند اقدام فوری نیستند."));

        Map<String,Object> result=new LinkedHashMap<>(); result.put("generatedAt",Instant.now()); result.put("scope",branchId==null?"PLATFORM":"BRANCH");
        result.put("branchId",branchId); result.put("methodology","Operational heuristics: weekly appointment trend and 30-day stock outflow average");
        result.put("disclaimer","برآوردها صرفاً برای برنامه‌ریزی عملیاتی هستند؛ داده کم یا تغییر شرایط می‌تواند دقت را کاهش دهد. این خروجی توصیه پزشکی یا تشخیص بالینی نیست.");
        result.put("appointmentTrend",Map.of("weeklyHistory",weeklyHistory,"forecast",forecast,"averagePerWeek",round(avg),"trendPercent",round(trend),"sampleWeeks",weeksWithAppointments,"appointmentsObserved",history.size()));
        result.put("inventorySignals",inventorySignals); result.put("recommendations",recommendations);
        return result;
    }

    private double linearSlope(List<Long> values) {
        int n=values.size(); if(n<2) return 0; double meanX=(n-1)/2.0;
        double meanY=values.stream().mapToLong(Long::longValue).average().orElse(0); double numerator=0,denominator=0;
        for(int i=0;i<n;i++){numerator+=(i-meanX)*(values.get(i)-meanY);denominator+=(i-meanX)*(i-meanX);} return denominator==0?0:numerator/denominator;
    }
    private double round(double value){return Math.round(value*10.0)/10.0;}
}
