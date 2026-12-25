package com.ashkan.smartclinic.audit;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.*;

@Aspect
@Component
public class AuditAspect {
    private final AuditLogService audit;
    public AuditAspect(AuditLogService audit) { this.audit = audit; }

    @Around("execution(public * com.ashkan.smartclinic..*Service.create(..)) || " +
            "execution(public * com.ashkan.smartclinic..*Service.update(..)) || " +
            "execution(public * com.ashkan.smartclinic..*Service.delete(..)) || " +
            "execution(public * com.ashkan.smartclinic..*Service.changeStatus(..)) || " +
            "execution(public * com.ashkan.smartclinic..*Service.setEnabled(..)) || " +
            "execution(public * com.ashkan.smartclinic..*Service.assignProfile(..)) || " +
            "execution(public * com.ashkan.smartclinic.billing.BillingService.createInvoice(..)) || " +
            "execution(public * com.ashkan.smartclinic.billing.BillingService.pay(..)) || " +
            "execution(public * com.ashkan.smartclinic.billing.BillingService.createProvider(..)) || " +
            "execution(public * com.ashkan.smartclinic.billing.BillingService.createPolicy(..)) || " +
            "execution(public * com.ashkan.smartclinic.billing.BillingService.createSettlement(..)) || " +
            "execution(public * com.ashkan.smartclinic.billing.BillingService.settle(..))")
    public Object auditMutation(ProceedingJoinPoint joinPoint) throws Throwable {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication == null ? "anonymous" : authentication.getName();
        String serviceName = joinPoint.getTarget().getClass().getSimpleName();
        String resource = serviceName.endsWith("Service") ? serviceName.substring(0, serviceName.length() - 7) : serviceName;
        String action = joinPoint.getSignature().getName().toUpperCase(java.util.Locale.ROOT);
        String path = null;
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest(); path = request.getRequestURI();
        }
        try {
            Object result = joinPoint.proceed();
            audit.record(username, action, resource, path, true);
            return result;
        } catch (Throwable ex) {
            try { audit.record(username, action, resource, path, false); } catch (RuntimeException ignored) { }
            throw ex;
        }
    }
}
