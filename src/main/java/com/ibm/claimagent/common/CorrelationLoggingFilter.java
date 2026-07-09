package com.ibm.claimagent.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationLoggingFilter extends OncePerRequestFilter {

    private static final String CLAIM_ID_HEADER = "X-Claim-Id";
    private static final String MDC_KEY = "claimId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String claimId = request.getHeader(CLAIM_ID_HEADER);
        if (claimId == null || claimId.isBlank()) {
            claimId = UUID.randomUUID().toString();
        }

        MDC.put(MDC_KEY, claimId);
        response.setHeader(CLAIM_ID_HEADER, claimId);

        long start = System.currentTimeMillis();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            logger.debug(String.format("[%s] %s %s → %d (%dms)",
                    claimId,
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    elapsed));
            MDC.remove(MDC_KEY);
        }
    }
}
