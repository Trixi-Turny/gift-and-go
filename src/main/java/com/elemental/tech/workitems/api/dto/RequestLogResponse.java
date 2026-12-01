package com.elemental.tech.workitems.api.dto;

import java.time.Instant;

public record RequestLogResponse(
        String requestId,
        String requestUri,
        Instant requestTimestamp,
        int responseCode,
        String requestIpAddress,
        String requestCountryCode,
        String requestIsp,
        long timeLapsedMs
) {
}
