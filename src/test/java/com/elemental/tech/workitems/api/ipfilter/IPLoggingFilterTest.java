package com.elemental.tech.workitems.api.ipfilter;

import com.elemental.tech.workitems.api.ipfilter.service.IpAddressValidatorService;
import com.elemental.tech.workitems.domain.RequestLog;
import com.elemental.tech.workitems.persistence.RequestLogRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IPLoggingFilterTest {

    @Mock
    private IpAddressValidatorService ipAddressValidatorService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private  RequestLogRepository requestLogRepository;

    @InjectMocks
    private IPLoggingFilter ipFilter;

    private static final String IP_ADDRESS = "127.0.0.1";

    @BeforeEach
    public void setup() throws IOException {
        when(request.getRemoteAddr()).thenReturn(IP_ADDRESS);

    }

    @Test
    void shouldBlockRequestsWhenForbiddenDetails() throws Exception {
        // Given

        when(response.getWriter()).thenReturn(new PrintWriter(new StringWriter()));
        when(ipAddressValidatorService.isForbiddenRequest(IP_ADDRESS)).thenReturn(true);

        //When
        ipFilter.doFilterInternal(request, response, filterChain);
        // Then
       verify(response).setStatus(SC_FORBIDDEN);
       verify(requestLogRepository, atMostOnce()).save(any(RequestLog.class));


    }


    @Test
    void shouldAllowValidRequests() throws Exception {
        // Given
        when(ipAddressValidatorService.isForbiddenRequest(IP_ADDRESS)).thenReturn(false);

        //When
        ipFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify( response, never()).setStatus(SC_FORBIDDEN);
        verify(requestLogRepository, atMostOnce()).save(any(RequestLog.class));

    }

}