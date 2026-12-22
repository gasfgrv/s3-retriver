package com.gasfgrv.s3retriver.infra.inputs.web.filters;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        var stopWatch = new StopWatch("request");
        stopWatch.start();

        try {
            log.info("Request received: {} {}", request.getMethod().toUpperCase(), request.getRequestURI());
            filterChain.doFilter(request, response);
        } finally {
            stopWatch.stop();
            log.info("Request processed in {} ms", stopWatch.getTotalTimeMillis());
        }
    }

}
