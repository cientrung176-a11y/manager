package com.taskflow.service.impl;
import com.taskflow.dto.request.ProjectRequest;
import com.taskflow.dto.response.*;
import com.taskflow.entity.*;
import com.taskflow.exception.AppException;
import com.taskflow.repository.*;
import com.taskflow.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Override @Transactional
    public ProjectResponse create(ProjectRequest req, String email) {
        User owner = getUser(email);
        return toResponse(projectRepository.save(
            Project.builder().name(req.getName()).description(req.getDescription()).owner(owner).build())); }

    @Override @Transactional(readOnly=true)
    public ProjectResponse getById(Long id, String email) {
        Project p = getProject(id); checkOwner(p, email); return toResponse(p); }

    @Override @Transactional(readOnly=true)
    public PageResponse<ProjectResponse> listOwned(String email, Pageable pageable) {
        User owner = getUser(email);
        Page<Project> page = projectRepository.findByOwnerId(owner.getId(), pageable);
        return PageResponse.<ProjectResponse>builder()
            .items(page.getContent().stream().map(this::toResponse).toList())
            .total(page.getTotalElements()).page(page.getNumber()+1)
            .pageSize(page.getSize()).totalPages(page.getTotalPages()).build(); }

    @Override @Transactional
    public ProjectResponse update(Long id, ProjectRequest req, String email) {
        Project p = getProject(id); checkOwner(p, email);
        if (req.getName() != null) p.setName(req.getName());
        if (req.getDescription() != null) p.setDescription(req.getDescription());
        if (req.getStatus() != null) p.setStatus(req.getStatus());
        return toResponse(projectRepository.save(p)); }

    @Override @Transactional
    public void delete(Long id, String email) {
        Project p = getProject(id); checkOwner(p, email); p.softDelete(); projectRepository.save(p); }

    private Project getProject(Long id) {
        return projectRepository.findById(id).orElseThrow(() -> AppException.notFound("Project not found")); }
    private User getUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> AppException.notFound("User not found")); }
    private void checkOwner(Project p, String email) {
        if (!p.getOwner().getEmail().equals(email)) throw AppException.forbidden("Access denied"); }
    private ProjectResponse toResponse(Project p) {
        return ProjectResponse.builder().id(p.getId()).name(p.getName()).description(p.getDescription())
            .status(p.getStatus()).ownerId(p.getOwner().getId())
            .taskCount(projectRepository.countActiveTasks(p.getId()))
            .createdAt(p.getCreatedAt()).updatedAt(p.getUpdatedAt()).build(); }
}
