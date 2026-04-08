package com.taskflow.service;
import com.taskflow.dto.request.ProjectRequest;
import com.taskflow.dto.response.*;
import org.springframework.data.domain.Pageable;
public interface ProjectService {
    ProjectResponse create(ProjectRequest req, String ownerEmail);
    ProjectResponse getById(Long id, String requesterEmail);
    PageResponse<ProjectResponse> listOwned(String ownerEmail, Pageable pageable);
    ProjectResponse update(Long id, ProjectRequest req, String requesterEmail);
    void delete(Long id, String requesterEmail);
}
