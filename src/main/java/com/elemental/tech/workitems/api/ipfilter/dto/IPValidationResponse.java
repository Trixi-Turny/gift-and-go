package com.elemental.tech.workitems.api.ipfilter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record IPValidationResponse(String countryCode, String isp, String status, String message) {
};
