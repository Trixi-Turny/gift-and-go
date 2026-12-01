package com.elemental.tech.workitems.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "request_log")
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class RequestLog {

    @Id
    private String requestId;

    private String requestUri;

    private Instant requestTimestamp;

    private int responseCode;

    @Column(nullable = true)
    private String requestIpAddress;

    @Column(nullable = true)
    private String requestCountryCode;

    @Column(nullable = true)
    private String requestIsp;

    private long timeLapsedMs;
}