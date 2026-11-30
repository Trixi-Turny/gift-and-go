package com.elemental.tech.workitems.service;

import com.elemental.tech.workitems.api.dto.CreateWorkItemRequest;
import com.elemental.tech.workitems.api.dto.UpdateWorkItemRequest;
import com.elemental.tech.workitems.api.dto.WorkItemResponse;
import com.elemental.tech.workitems.api.exception.WorkItemNotFoundException;
import com.elemental.tech.workitems.domain.WorkItem;
import com.elemental.tech.workitems.persistence.WorkItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class WorkItemService {

    private final WorkItemRepository repository;

    @Transactional
    public WorkItemResponse create(CreateWorkItemRequest request) {
        WorkItem workItem = new WorkItem(
                request.title(),
                request.description(),
                WorkItem.Priority.valueOf(request.priority().name())
        );

        WorkItem saved = repository.save(workItem);
        return WorkItemMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<WorkItemResponse> list() {
        return repository.findAll()
                .stream()
                .map(WorkItemMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkItemResponse get(long id) {
        WorkItem workItem = workItemById(id);
        return WorkItemMapper.toResponse(workItem);
    }

    @Transactional(readOnly = true)
    private WorkItem workItemById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new WorkItemNotFoundException(id));
    }

    @Transactional
    public WorkItemResponse update(Long id, UpdateWorkItemRequest request) {
        WorkItem workItem = workItemById(id);

        workItem.transitionTo(request.status());
        WorkItem saved = repository.save(workItem);
        return WorkItemMapper.toResponse(saved);

    }
}