package com.elemental.tech.workitems.api.ipfilter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public final class IPValidationResponse {
    private final String countryCode;
    private final String isp;
    private final String status;
    private final String message;

};
