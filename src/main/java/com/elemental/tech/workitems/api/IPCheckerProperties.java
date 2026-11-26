package com.elemental.tech.workitems.api;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "service.ip-validation")
@Data
public class IPCheckerProperties {

    private List<String> forbiddenIps;
    private List<String> forbiddenHosts;

}
