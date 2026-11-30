package com.elemental.tech.workitems.api.ipfilter;


import com.elemental.tech.workitems.api.exception.IpValidatorServiceException;
import com.elemental.tech.workitems.api.ipfilter.dto.IPValidationResponse;
import com.elemental.tech.workitems.api.ipfilter.service.IpAddressValidatorService;
import com.elemental.tech.workitems.domain.RequestLog;
import com.elemental.tech.workitems.persistence.RequestLogRepository;
import jakarta.annotation.Nonnull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class IPLoggingFilter extends OncePerRequestFilter {

    private final IpAddressValidatorService validatorService;

    private final RequestLogRepository requestLogRepository;

    @Autowired
    public IPLoggingFilter(IpAddressValidatorService validatorService, RequestLogRepository requestLogRepository) {
        this.validatorService = validatorService;
        this.requestLogRepository = requestLogRepository;
    }

    @Override
    public void doFilterInternal(@Nonnull HttpServletRequest request,
                                 @Nonnull HttpServletResponse response,
                                 @Nonnull FilterChain filterchain) throws IOException {
        String clientIp = retrieveClientIp(request);

        String requestId = UUID.randomUUID().toString();
        Instant requestStartTimestamp = Instant.now();
        long startTime = System.nanoTime();
        String requestUri = request.getRequestURI();

        IPValidationResponse ipValidationResponse = null;
        try {
            ipValidationResponse = validatorService.validateIP(clientIp);

            if (validatorService.isForbiddenRequest(clientIp)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("Blocked IP address");
                return;
            }
            filterchain.doFilter(request, response);
        } catch (Exception e) {
            log.error("Could not validate IP address", e);
            throw new IpValidatorServiceException("IP validation failed");

        } finally {

            long timeLapsedMs =
                    TimeUnit.NANOSECONDS.toMillis((System.nanoTime() - startTime));

            int responseCode = response.getStatus();

            RequestLog requestLog = new RequestLog(
                    requestId,
                    requestUri,
                    requestStartTimestamp,
                    responseCode,
                    clientIp,
                    ipValidationResponse != null
                            ? ipValidationResponse.countryCode() : null,
                    ipValidationResponse != null
                            ? ipValidationResponse.isp() : null,
                    timeLapsedMs
            );
            try {
                requestLogRepository.save(requestLog);
            } catch (Exception ex) {
                // Logging failure should not break the HTTP request.
                log.error("Could not save request log", ex);

            }
        }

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

