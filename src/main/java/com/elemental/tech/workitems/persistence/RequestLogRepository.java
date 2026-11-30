package com.elemental.tech.workitems.persistence;

import com.elemental.tech.workitems.domain.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestLogRepository
        extends JpaRepository<RequestLog, String> {
}