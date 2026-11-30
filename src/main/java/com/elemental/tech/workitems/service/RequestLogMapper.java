package com.elemental.tech.workitems.service;

import com.elemental.tech.workitems.api.dto.RequestLogResponse;
import com.elemental.tech.workitems.domain.RequestLog;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RequestLogMapper {

    static RequestLogResponse toResponse(RequestLog requestLog) {
        return new RequestLogResponse(
                requestLog.getRequestId(),
                requestLog.getRequestUri(),
                requestLog.getRequestTimestamp(),
                requestLog.getResponseCode(),
                requestLog.getRequestIpAddress(),
                requestLog.getRequestCountryCode(),
                requestLog.getRequestIsp(),
                requestLog.getTimeLapsedMs());
    }
}