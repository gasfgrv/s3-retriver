package com.gasfgrv.s3retriver.infra.inputs.web.filters;

import static org.assertj.core.api.Assertions.assertThatException;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

class RequestLoggingFilterTest {

    private final RequestLoggingFilter filter = new RequestLoggingFilter();

    @Test
    void passesRequestToFilterChain() throws ServletException, IOException {
        var request = mock(HttpServletRequest.class);
        var response = mock(HttpServletResponse.class);
        var chain = mock(FilterChain.class);
        doReturn("GET").when(request).getMethod();
        doReturn("/api/v1/products").when(request).getRequestURI();

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void propagatesServletExceptionFromFilterChain() throws ServletException, IOException {
        var request = mock(HttpServletRequest.class);
        var response = mock(HttpServletResponse.class);
        var chain = mock(FilterChain.class);
        var failure = new ServletException("downstream failure");
        doReturn("GET").when(request).getMethod();
        doReturn("/api/v1/products").when(request).getRequestURI();
        doThrow(failure).when(chain).doFilter(request, response);

        assertThatException()
                .isThrownBy(() -> filter.doFilter(request, response, chain))
                .isSameAs(failure);
    }

}
