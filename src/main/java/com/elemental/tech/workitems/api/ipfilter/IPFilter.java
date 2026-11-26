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
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class IPFilter extends OncePerRequestFilter {

    @Autowired
    private IPFilterConfiguration ipFilterConfiguration;
    private static final WebClient webClient = WebClient.builder().build();

    public boolean isForbiddenRequest(IPValidationResponse response) {

        if (response != null) {

            return ipFilterConfiguration.forbiddenDataCentres().contains(response.isp())
                    || ipFilterConfiguration.forbiddenCountryCodes().contains(response.countryCode());
        }
        return true;
    }

    public IPValidationResponse validateIP(String ip) {

        IPValidationResponse response =
                webClient.get().uri(ipFilterConfiguration.validationUrl() + ip)
                        .retrieve()
                        .bodyToMono(IPValidationResponse.class)
                        .onErrorResume(e -> Mono.empty())
                        .block();
        return response;
    }


    private String getclientIp(HttpServletRequest request) {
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

    @Override
    protected void doFilterInternal(@Nonnull HttpServletRequest request,
                                    @Nonnull HttpServletResponse response,
                                    @Nonnull FilterChain filterchain) throws ServletException, IOException {
        String clientIp = getclientIp(request);
        if (isForbiddenRequest(validateIP(clientIp))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Blocked IP address");
            return;
        }
        filterchain.doFilter(request, response);
    }
}

