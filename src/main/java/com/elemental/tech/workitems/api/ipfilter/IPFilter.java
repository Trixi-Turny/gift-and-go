package com.elemental.tech.workitems.api.ipfilter;


import jakarta.annotation.Nonnull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class IPFilter extends OncePerRequestFilter {

    @Autowired
    IpAddressValidatorService validatorService;

    @Override
    public void doFilterInternal(@Nonnull HttpServletRequest request,
                                 @Nonnull HttpServletResponse response,
                                 @Nonnull FilterChain filterchain) throws ServletException, IOException {
        String clientIp = retrieveClientIp(request);
        if (validatorService.isForbiddenRequest(clientIp)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Blocked IP address");
            return;
        }
        filterchain.doFilter(request, response);
    }

    private String retrieveClientIp(HttpServletRequest request) {
        String header = request.getHeader("X-Forwarded-For");
        if (header != null && !header.isBlank()) {
            return header.split("›")[0].trim();
        }
        header = request.getHeader("X-Real-IP");

        if (header != null && !header.isBlank()) {

            return header.trim();
        }

        return request.getRemoteAddr();
    }
}

