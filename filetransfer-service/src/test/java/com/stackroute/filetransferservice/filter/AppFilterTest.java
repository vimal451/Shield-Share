package com.stackroute.filetransferservice.filter;

import com.stackroute.common.security.JwtUtil;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AppFilterTest {

    private static final String SECRET = "unit-test-secret-unit-test-secret-1234";
    private final AppFilter filter = new AppFilter(SECRET, 60_000);
    private final FilterChain chain = mock(FilterChain.class);

    @Test
    void validTokenPassesAndSetsCreatedBy() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/v1/route/");
        req.addHeader("Authorization", "Bearer " + new JwtUtil(SECRET, 60_000).generate("a@b.com"));
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(req, res, chain);
        verify(chain).doFilter(any(), any());
        assertEquals("a@b.com", req.getAttribute("createdBy"));
    }

    @Test
    void missingTokenIs401AndChainIsNotCalled() throws Exception {
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest("GET", "/api/v1/route/"), res, chain);
        assertEquals(401, res.getStatus());
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void forgedTokenIs401AndChainIsNotCalled() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/v1/route/");
        req.addHeader("Authorization", "Bearer " + new JwtUtil("another-secret-another-secret-123456", 60_000).generate("a@b.com"));
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(req, res, chain);
        assertEquals(401, res.getStatus());
        verify(chain, never()).doFilter(any(), any());
    }
}
