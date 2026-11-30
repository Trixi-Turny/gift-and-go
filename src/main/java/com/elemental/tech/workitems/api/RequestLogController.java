package com.elemental.tech.workitems.api;


import com.elemental.tech.workitems.api.dto.RequestLogResponse;
import com.elemental.tech.workitems.service.RequestLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/request-logs")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class RequestLogController {

    private final RequestLogService requestLogService;

    @GetMapping
    public List<RequestLogResponse> list() {
        return requestLogService.list();
    }

}
