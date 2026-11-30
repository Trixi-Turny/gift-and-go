package com.elemental.tech.workitems.api;


import com.elemental.tech.workitems.api.dto.CreateWorkItemRequest;
import com.elemental.tech.workitems.api.dto.UpdateWorkItemRequest;
import com.elemental.tech.workitems.api.dto.WorkItemResponse;
import com.elemental.tech.workitems.api.exception.ForbiddenStateTransitionException;
import com.elemental.tech.workitems.api.exception.WorkItemNotFoundException;
import com.elemental.tech.workitems.domain.WorkItem;
import com.elemental.tech.workitems.service.WorkItemService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(GlobalExceptionHandler.class)
class WorkItemControllerIT {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    WorkItemService service;

    ObjectMapper objectMapper = new ObjectMapper();

    WorkItemController controller;


    @BeforeEach
    public void setup() {
        controller = new WorkItemController(service);

    }

    @Test
    void reqShouldReturn() throws Exception {
        mvc.perform(get("/api/work-items"))
                .andExpect(status().isOk());
    }


    @Test
    void shouldCreateWorkItem() throws Exception {

        CreateWorkItemRequest request = new CreateWorkItemRequest("Some Title", "Some Desc", CreateWorkItemRequest.Priority.HIGH);

        when(service.create(any(CreateWorkItemRequest.class))).thenReturn(
                new WorkItemResponse(1L, "Some Title", "Some Desc", "OPEN", "HIGH", Instant.now(), Instant.now()));

        mvc.perform(post("/api/work-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Some Title"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.status").value("OPEN"));
        ;

    }

    @Test
    void shouldRejectBlankTitle() throws Exception {

        CreateWorkItemRequest request = new CreateWorkItemRequest("", "Some Desc", CreateWorkItemRequest.Priority.HIGH);


        mvc.perform(post("/api/work-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldGetWorkItem() throws Exception {

        when(service.get(1L)).thenReturn(
                new WorkItemResponse(
                        1L,
                        "Some Title",
                        "Some Desc",
                        "OPEN",
                        "HIGH",
                        Instant.now(),
                        Instant.now()
                )
        );

        mvc.perform(get("/api/work-items/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Some Title"))
                .andExpect(jsonPath("$.description").value("Some Desc"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("HIGH"));

    }

    // 5. Work item not found

    @Test
    void shouldReturn404WhenWorkItemDoesNotExist()
            throws Exception {

        when(service.get(999L))
                .thenThrow(new WorkItemNotFoundException(999L));

        mvc.perform(get("/api/work-items/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateWorkItemStatus() throws Exception {

        UpdateWorkItemRequest request = new UpdateWorkItemRequest(WorkItem.Status.IN_PROGRESS);


        when(service.update(1L, request))
                .thenReturn(
                        new WorkItemResponse(
                                1L,
                                "Some Title",
                                "Some Desc",
                                "IN_PROGRESS", "HIGH",
                                Instant.now(),
                                Instant.now()
                        )
                );

        mvc.perform(patch("/api/work-items/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("IN_PROGRESS"));

    }

    @Test
    void shouldRejectInvalidStatusTransition()
            throws Exception {

        UpdateWorkItemRequest request = new UpdateWorkItemRequest( WorkItem.Status.OPEN);

        when(service.update(1L, request))
                .thenThrow(new ForbiddenStateTransitionException("Cannot transition from OPEN  to OPEN"));

        mvc.perform(patch("/api/work-items/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
}


