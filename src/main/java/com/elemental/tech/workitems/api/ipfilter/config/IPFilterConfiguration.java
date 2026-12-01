package com.elemental.tech.workitems.api.ipfilter.config;


import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "service.ip-validation")
public record IPFilterConfiguration(
        @NotEmpty String validationUrl,
        @NotEmpty List<String> forbiddenCountryCodes,
        @NotEmpty List<String> forbiddenDataCentres) {
}
