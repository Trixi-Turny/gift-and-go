package com.elemental.tech.workitems.api.ipfilter;

import com.elemental.tech.workitems.api.ipfilter.config.IPFilterConfiguration;
import com.elemental.tech.workitems.api.ipfilter.service.IpAddressValidatorService;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.mockito.Mockito.when;


@ExtendWith({SpringExtension.class, MockitoExtension.class})
@EnableConfigurationProperties({IPFilterConfiguration.class})
@Import(IpAddressValidatorServiceTest.Config.class)
class IpAddressValidatorServiceTest {

    @Mock
    IPFilterConfiguration ipFilterConfiguration;

    @Autowired
    @InjectMocks
    private IpAddressValidatorService service;

    @Autowired
    private WireMockServer server;


    @TestConfiguration
    static class Config {
        @Bean
        public WireMockServer webServer() {
            WireMockServer wireMockServer = new WireMockServer(WireMockConfiguration.options().dynamicPort());
            wireMockServer.start();
            return wireMockServer;
        }

        @Bean
        public WebClient webClient(WireMockServer server) {
            return WebClient.builder().baseUrl(server.baseUrl()).build();
        }

        @Bean
        public IpAddressValidatorService client(WebClient webClient) {
            return new IpAddressValidatorService(webClient);
        }
    }

    @BeforeEach
    public void setup() throws IOException {
        when(ipFilterConfiguration.forbiddenCountryCodes()).thenReturn(List.of("US", "CH"));
        when(ipFilterConfiguration.forbiddenDataCentres()).thenReturn(List.of("Google LLP"));

        server.start();
    }

    public void stubJsonValidationResponse(String response) {

        server.stubFor(
                get(urlEqualTo("/127.0.0.1"))
                        .willReturn(
                                aResponse()
                                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                                        .withBody(response)));


    }

    @Test
    public void validateForbiddenIPResponseWhenForbiddenCountryCode() {

        //Given
        String response = """
                {"isp": "Some Host",
                 "countryCode": "CH"
                 }""";
        //When
        stubJsonValidationResponse(response);
        //Then
        Assertions.assertTrue(service.isForbiddenRequest("127.0.0.1"));
    }


    @Test
    public void validateValidIPResponse() {
        //Given
        String response = """
                {"isp": "Some Host",
                 "countryCode": "HU"
                 }""";

        //When
        stubJsonValidationResponse(response);

        //Then
        Assertions.assertFalse(service.isForbiddenRequest("127.0.0.1"));
    }

    @Test
    public void validateForbiddenIPResponseWhenForbiddenCountryAndIsp() {
        //Given
        String response = """
                {"isp": "Google LLP",
                 "countryCode": "CH"
                 }""";


        //When
        stubJsonValidationResponse(response);

        //Then
        Assertions.assertTrue(service.isForbiddenRequest("127.0.0.1"));
    }
}