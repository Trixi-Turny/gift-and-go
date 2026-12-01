package com.elemental.tech.workitems.api.ipfilter.service;

import com.elemental.tech.workitems.api.ipfilter.dto.IPValidationResponse;

public interface IpAddressValidator {
    
     boolean isForbiddenRequest(String ip);

    IPValidationResponse fetchIpInformation(String ip);
}
