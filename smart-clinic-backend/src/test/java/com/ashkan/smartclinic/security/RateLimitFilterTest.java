package com.ashkan.smartclinic.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RateLimitFilterTest {
    @Test
    void blocksRequestsAfterConfiguredLimit() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(new ObjectMapper(), 1, 1, 60);
        MockHttpServletRequest first = new MockHttpServletRequest("GET", "/api/patients");
        first.setRemoteAddr("192.0.2.10");
        MockHttpServletResponse firstResponse = new MockHttpServletResponse();
        filter.doFilter(first, firstResponse, new MockFilterChain());
        assertEquals(200, firstResponse.getStatus());

        MockHttpServletRequest second = new MockHttpServletRequest("GET", "/api/patients");
        second.setRemoteAddr("192.0.2.10");
        MockHttpServletResponse secondResponse = new MockHttpServletResponse();
        filter.doFilter(second, secondResponse, new MockFilterChain());
        assertEquals(429, secondResponse.getStatus());
        assertEquals("1", secondResponse.getHeader("Retry-After"));
    }
}
