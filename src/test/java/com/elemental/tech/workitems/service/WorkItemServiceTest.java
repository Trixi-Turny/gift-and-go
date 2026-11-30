package com.elemental.tech.workitems.service;

import com.elemental.tech.workitems.api.dto.CreateWorkItemRequest;
import com.elemental.tech.workitems.api.dto.UpdateWorkItemRequest;
import com.elemental.tech.workitems.api.dto.WorkItemResponse;
import com.elemental.tech.workitems.api.exception.ForbiddenStateTransitionException;
import com.elemental.tech.workitems.api.exception.WorkItemNotFoundException;
import com.elemental.tech.workitems.domain.WorkItem;
import com.elemental.tech.workitems.persistence.WorkItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class WorkItemServiceTest {


    @Mock
    private WorkItemRepository repository;

    @InjectMocks
    private WorkItemService service;

    private WorkItem workItem;

    @BeforeEach
    void setUp() {
        workItem = new WorkItem(
                "Some Title",
                "Some Desc",
                WorkItem.Priority.HIGH
        );
    }

    @Test
    void create_shouldSaveWorkItemAndReturnResponse() {
        // Given
        CreateWorkItemRequest request = new CreateWorkItemRequest(
                "Some Title",
                "Some Desc",
                CreateWorkItemRequest.Priority.HIGH
        );

        ReflectionTestUtils.setField(workItem, "id", 100L);

        when(repository.save(any(WorkItem.class))).thenReturn(workItem);

        // When
        WorkItemResponse response = service.create(request);

        // Then
        assertNotNull(response);

        ArgumentCaptor<WorkItem> captor =
                ArgumentCaptor.forClass(WorkItem.class);

        verify(repository).save(captor.capture());

        WorkItem savedWorkItem = captor.getValue();

        assertNotNull(savedWorkItem);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void list_shouldReturnEmptyListWhenNoWorkItemsExist() {
        // Given
        when(repository.findAll()).thenReturn(List.of());

        //When
        List<WorkItemResponse> response = service.list();

        //Then
        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(repository).findAll();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void get_shouldReturnWorkItemWhenItExists() {
        //Given
        long id = 1L;

        when(repository.findById(id)).thenReturn(Optional.of(workItem));

        ReflectionTestUtils.setField(workItem, "id", 100L);

        //When
        WorkItemResponse response = service.get(id);

        //Then
        assertNotNull(response);

        verify(repository).findById(id);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void get_shouldThrowWorkItemNotFoundExceptionWhenItDoesNotExist() {
        // Given
        long id = 999L;

        when(repository.findById(id)).thenReturn(Optional.empty());

        //When
        //Then
        assertThrows(
                WorkItemNotFoundException.class,
                () -> service.get(id)
        );

        verify(repository).findById(id);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void update_shouldUpdateWorkItemWhenItExists() {
        //Given
        long id = 1L;

        when(repository.findById(id)).thenReturn(Optional.of(workItem));
        when(repository.save(any(WorkItem.class))).thenReturn(workItem);
        ReflectionTestUtils.setField(workItem, "id", 100L);

        UpdateWorkItemRequest request =
                new UpdateWorkItemRequest(WorkItem.Status.IN_PROGRESS);


        //When
        WorkItemResponse response = service.update(id, request);

        //Then
        assertNotNull(response);

        verify(repository).findById(id);
        verify(repository).save(workItem);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void update_shouldThrowForbiddenStateTransitionException() {
        // Arrange
        long id = 999L;
        when(repository.findById(id)).thenReturn(Optional.of(workItem));


        UpdateWorkItemRequest request =
                new UpdateWorkItemRequest(WorkItem.Status.OPEN);

        // Act & Assert
        assertThrows(
                ForbiddenStateTransitionException.class,
                () -> service.update(id, request)
        );

        verify(repository).findById(id);

        verify(repository, never()).save(any());
    }
}