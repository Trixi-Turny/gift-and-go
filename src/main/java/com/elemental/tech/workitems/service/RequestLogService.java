package com.elemental.tech.workitems.service;


import com.elemental.tech.workitems.api.dto.RequestLogResponse;
import com.elemental.tech.workitems.persistence.RequestLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class RequestLogService {

    private final RequestLogRepository repository;

    @Transactional(readOnly = true)
    public List<RequestLogResponse> list() {
        return repository.findAll()
                .stream()
                .map(RequestLogMapper::toResponse)
                .toList();
    }

}
