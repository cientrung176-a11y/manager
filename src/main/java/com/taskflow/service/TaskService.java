package com.taskflow.service;
import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.response.*;
import com.taskflow.enums.TaskStatus;
import org.springframework.data.domain.Pageable;
public interface TaskService {
    TaskResponse create(Long projectId, TaskRequest req, String email);
    TaskResponse getById(Long id, String email);
    PageResponse<TaskResponse> listByProject(Long projectId, TaskStatus status, Pageable pageable, String email);
    TaskResponse update(Long id, TaskRequest req, String email);
    void delete(Long id, String email);
}
