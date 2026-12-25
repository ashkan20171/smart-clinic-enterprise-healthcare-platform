package com.ashkan.smartclinic.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class TenantBoundaryWebConfig implements WebMvcConfigurer {
    private final TenantBoundaryInterceptor interceptor;
    public TenantBoundaryWebConfig(TenantBoundaryInterceptor interceptor) { this.interceptor=interceptor; }
    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor).addPathPatterns("/api/**");
    }
}
