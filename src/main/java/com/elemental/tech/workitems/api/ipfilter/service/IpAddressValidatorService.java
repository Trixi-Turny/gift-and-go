package com.elemental.tech.workitems.api.ipfilter.service;


import com.elemental.tech.workitems.api.exception.IpValidatorServiceException;
import com.elemental.tech.workitems.api.ipfilter.config.IPFilterConfiguration;
import com.elemental.tech.workitems.api.ipfilter.dto.IPValidationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

import java.io.IOException;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class IpAddressValidatorService implements IpAddressValidator {


    private final WebClient webClient;
    private final IPFilterConfiguration ipFilterConfiguration;

    @Override
    public boolean isForbiddenRequest(String Ip) {

        IPValidationResponse response = fetchIpInformation(Ip);


        if (response != null) {
            boolean isForbiddenCountry = false;
            boolean isForbiddenIsp = false;
            if (response.isp() != null) {
                isForbiddenIsp = ipFilterConfiguration.forbiddenDataCentres().contains(response.isp());
            }
            if (response.countryCode() != null) {

                isForbiddenCountry = ipFilterConfiguration.forbiddenCountryCodes().contains(response.countryCode());
            }
            return isForbiddenCountry || isForbiddenIsp;
        }

        return false;
    }

    @Override
    public IPValidationResponse fetchIpInformation(String ip) {
        return webClient.get().uri("/"+ip)
                .retrieve()
                .bodyToMono(IPValidationResponse.class)
                .retryWhen(Retry.max(5)
                        .filter(throwable -> throwable instanceof IOException))
                .doOnError(e -> {throw new IpValidatorServiceException("Could not retrieve IP information");})
                .block();
    }
}
