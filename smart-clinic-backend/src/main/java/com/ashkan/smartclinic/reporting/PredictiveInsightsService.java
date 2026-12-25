package com.ashkan.smartclinic.reporting;

import com.ashkan.smartclinic.billing.BillingService;
import com.ashkan.smartclinic.billing.Invoice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** Branch-scoped operational projections. Forecasts are planning estimates, never clinical predictions. */
@Service
@Transactional(readOnly = true)
public class PredictiveInsightsService {
    private final ReportSummaryService reports;
    private final BillingService billing;
    private final AnalyticsInsightsService analytics;

    public PredictiveInsightsService(ReportSummaryService reports, BillingService billing,
                                     AnalyticsInsightsService analytics) {
        this.reports = reports;
        this.billing = billing;
        this.analytics = analytics;
    }

    public Map<String, Object> predictions(String username, LocalDate requestedAsOf) {
        LocalDate asOf = requestedAsOf == null ? LocalDate.now() : requestedAsOf;
        LocalDate currentMonth = asOf.withDayOfMonth(1);
        List<Long> appointmentSamples = new ArrayList<>();
        List<Double> revenueSamples = new ArrayList<>();
        List<Map<String, Object>> history = new ArrayList<>();
        String scope = "UNKNOWN";

        // Six completed/current calendar months, always resolved using the authenticated user's scope.
        for (int i = 5; i >= 0; i--) {
            LocalDate month = currentMonth.minusMonths(i);
            LocalDate end = month.equals(currentMonth) ? asOf : month.plusMonths(1).minusDays(1);
            Map<String, Object> overview = reports.overview(month, end, username);
            if (i == 5) scope = String.valueOf(overview.get("scope"));
            long appointmentCount = number(overview.get("appointments"));
            BigDecimal billed = billing.issuedBetween(month, end, username).stream()
                    .filter(invoice -> invoice.getStatus().name().equals("VOID") == false)
                    .map(Invoice::getPatientDue).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            appointmentSamples.add(appointmentCount);
            revenueSamples.add(billed.doubleValue());
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("month", month.toString());
            point.put("appointments", appointmentCount);
            point.put("billedAmount", billed);
            history.add(point);
        }

        Forecast appointmentsForecast = forecast(appointmentSamples.stream().map(Long::doubleValue).toList());
        Forecast revenueForecast = forecast(revenueSamples);
        List<Map<String, Object>> forecast = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            LocalDate month = currentMonth.plusMonths(i);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("month", month.toString());
            row.put("expectedAppointments", Math.round(Math.max(0, appointmentsForecast.values().get(i - 1))));
            row.put("appointmentsLower", Math.round(Math.max(0, appointmentsForecast.values().get(i - 1) - appointmentsForecast.errorBand())));
            row.put("appointmentsUpper", Math.round(Math.max(0, appointmentsForecast.values().get(i - 1) + appointmentsForecast.errorBand())));
            row.put("expectedBilledAmount", BigDecimal.valueOf(Math.max(0, revenueForecast.values().get(i - 1))).setScale(2, java.math.RoundingMode.HALF_UP));
            row.put("revenueLower", BigDecimal.valueOf(Math.max(0, revenueForecast.values().get(i - 1) - revenueForecast.errorBand())).setScale(2, java.math.RoundingMode.HALF_UP));
            row.put("revenueUpper", BigDecimal.valueOf(Math.max(0, revenueForecast.values().get(i - 1) + revenueForecast.errorBand())).setScale(2, java.math.RoundingMode.HALF_UP));
            forecast.add(row);
        }

        LocalDate periodStart = asOf.minusDays(29);
        List<Map<String, Object>> doctorLoad = reports.doctorPerformance(periodStart, asOf, username).stream()
                .sorted(Comparator.comparingLong((Map<String, Object> row) -> number(row.get("appointments"))).reversed())
                .limit(5).toList();
        Map<String, Object> operational = analytics.insights(username, asOf);
        Object inventoryObject = operational.get("inventorySignals");
        int inventoryAlerts = inventoryObject instanceof List<?> list ? list.size() : 0;

        List<Map<String, Object>> alerts = new ArrayList<>();
        if (appointmentSamples.stream().mapToLong(Long::longValue).sum() < 10) {
            alerts.add(alert("LOW_DATA", "INFO", "داده تاریخی محدود", "پیش‌بینی‌ها با احتیاط تفسیر شوند؛ برای تحلیل بهتر داده عملیاتی بیشتری لازم است."));
        }
        if (appointmentsForecast.direction().equals("UP")) {
            alerts.add(alert("CAPACITY_REVIEW", "WARNING", "احتمال افزایش تقاضا", "ظرفیت پذیرش، برنامه شیفت‌ها و اتاق‌های قابل استفاده را پیش از ماه‌های آینده بررسی کنید."));
        } else if (appointmentsForecast.direction().equals("DOWN")) {
            alerts.add(alert("DEMAND_REVIEW", "INFO", "احتمال کاهش تقاضا", "لغو نوبت‌ها، دسترس‌پذیری و روند ثبت نوبت را از منظر عملیاتی بررسی کنید."));
        }
        if (revenueForecast.direction().equals("DOWN")) {
            alerts.add(alert("REVENUE_REVIEW", "WARNING", "روند نزولی مبلغ فاکتورهای صادرشده", "ترکیب خدمات، تعداد فاکتورهای صادرشده و مطالبات را بررسی کنید؛ این شاخص معادل وجه نقد دریافتی نیست."));
        }
        if (inventoryAlerts > 0) {
            alerts.add(alert("INVENTORY", "WARNING", "هشدار موجودی دارو", inventoryAlerts + " قلم دارو نیازمند بازبینی موجودی یا سفارش‌گذاری است."));
        }
        if (alerts.isEmpty()) alerts.add(alert("STABLE", "SUCCESS", "هشدار برجسته‌ای شناسایی نشد", "شاخص‌های عملیاتی بررسی‌شده در حال حاضر هشدار برجسته‌ای ندارند."));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("generatedAt", Instant.now());
        result.put("scope", scope);
        result.put("history", history);
        result.put("forecast", forecast);
        result.put("appointmentTrend", appointmentsForecast.direction());
        result.put("revenueTrend", revenueForecast.direction());
        double observedAppointments = appointmentSamples.stream().mapToLong(Long::longValue).sum();
        double combinedError = Math.max(appointmentsForecast.relativeError(), revenueForecast.relativeError());
        double confidence = observedAppointments < 10 ? 0.20 : Math.min(0.85, Math.max(0.20, 1.0 / (1.0 + combinedError)));
        result.put("confidence", confidence);
        result.put("doctorLoadLast30Days", doctorLoad);
        result.put("inventoryAlertCount", inventoryAlerts);
        result.put("alerts", alerts);
        result.put("methodology", "Six-month linear trend with residual-based planning interval; monthly appointment counts and issued invoice patientDue totals.");
        result.put("disclaimer", "پیش‌بینی‌ها برآورد آماری برای برنامه‌ریزی عملیاتی هستند، تضمین مالی یا توصیه پزشکی نیستند. مبلغ فاکتور صادرشده معادل وجه نقد وصول‌شده نیست و هزینه‌های عملیاتی در این نسخه مدل نشده‌اند.");
        return result;
    }

    private Forecast forecast(List<Double> values) {
        int n = values.size();
        double meanX = (n - 1) / 2.0;
        double meanY = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double numerator = 0, denominator = 0;
        for (int i = 0; i < n; i++) {
            numerator += (i - meanX) * (values.get(i) - meanY);
            denominator += (i - meanX) * (i - meanX);
        }
        double slope = denominator == 0 ? 0 : numerator / denominator;
        double intercept = meanY - slope * meanX;
        double squaredError = 0;
        for (int i = 0; i < n; i++) {
            double residual = values.get(i) - (intercept + slope * i);
            squaredError += residual * residual;
        }
        double error = Math.sqrt(squaredError / Math.max(1, n - 2));
        List<Double> future = new ArrayList<>();
        for (int i = 1; i <= 3; i++) future.add(Math.max(0, intercept + slope * (n - 1 + i)));
        String direction = slope > Math.max(1, Math.abs(meanY) * 0.05) ? "UP"
                : slope < -Math.max(1, Math.abs(meanY) * 0.05) ? "DOWN" : "STABLE";
        return new Forecast(future, error, direction, meanY == 0 ? 1 : error / Math.abs(meanY));
    }

    private Map<String, Object> alert(String code, String severity, String title, String detail) {
        return Map.of("code", code, "severity", severity, "title", title, "detail", detail);
    }
    private long number(Object value) { return value instanceof Number n ? n.longValue() : 0; }
    private record Forecast(List<Double> values, double errorBand, String direction, double relativeError) { }
}
