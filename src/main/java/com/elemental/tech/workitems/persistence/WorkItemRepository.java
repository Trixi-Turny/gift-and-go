package com.elemental.tech.workitems.persistence;

import com.elemental.tech.workitems.domain.WorkItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkItemRepository extends JpaRepository<WorkItem, Long> {

    Page<WorkItem> findByStatus(
            WorkItem.Status status,
            Pageable pageable);

    Page<WorkItem> findByPriority(
            WorkItem.Priority priority,
            Pageable pageable);

    Page<WorkItem> findByStatusAndPriority(
            WorkItem.Status status,
            WorkItem.Priority priority,
            Pageable pageable);
}

