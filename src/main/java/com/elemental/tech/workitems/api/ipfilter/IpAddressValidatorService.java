package com.elemental.tech.workitems.api.ipfilter;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class IpAddressValidatorService {
    @Autowired
    private IPFilterConfiguration ipFilterConfiguration;

    private final WebClient webClient;

    public IpAddressValidatorService(WebClient webClient) {
        this.webClient = webClient;
    }

    public boolean isForbiddenRequest(String Ip) {

        IPValidationResponse response = validateIP(Ip);


        if (response != null) {
            boolean isForbiddenCountry = false;
            boolean isForbiddenIsp = false;
            if (response.getIsp() != null) {
                isForbiddenIsp = ipFilterConfiguration.forbiddenDataCentres().contains(response.getIsp());
            }
            if (response.getCountryCode() != null) {

                isForbiddenCountry = ipFilterConfiguration.forbiddenCountryCodes().contains(response.getCountryCode());
            }
            return isForbiddenCountry || isForbiddenIsp;
        }

        return false;
    }

    public IPValidationResponse validateIP(String ip) {
        return webClient.get().uri("/"+ip)
                .retrieve()
                .bodyToMono(IPValidationResponse.class)
                .onErrorResume(e -> Mono.empty()) // We could think about what's best to do here
                .block();
    }


}
