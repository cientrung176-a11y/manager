package com.taskflow.service.impl;
import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.response.*;
import com.taskflow.entity.*;
import com.taskflow.enums.*;
import com.taskflow.exception.AppException;
import com.taskflow.repository.*;
import com.taskflow.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Override @Transactional
    public TaskResponse create(Long projectId, TaskRequest req, String email) {
        Project project = getProjectAndCheck(projectId, email);
        User assignee = req.getAssigneeId() != null
            ? userRepository.findById(req.getAssigneeId()).orElseThrow(() -> AppException.notFound("Assignee not found"))
            : null;
        Task task = Task.builder().title(req.getTitle()).description(req.getDescription())
            .priority(req.getPriority() != null ? req.getPriority() : TaskPriority.MEDIUM)
            .dueDate(req.getDueDate()).project(project).assignee(assignee).build();
        return toResponse(taskRepository.save(task)); }

    @Override @Transactional(readOnly=true)
    public TaskResponse getById(Long id, String email) {
        Task t = getTask(id); checkProjectOwner(t.getProject(), email); return toResponse(t); }

    @Override @Transactional(readOnly=true)
    public PageResponse<TaskResponse> listByProject(Long projectId, TaskStatus status, Pageable pageable, String email) {
        getProjectAndCheck(projectId, email);
        Page<Task> page = status != null
            ? taskRepository.findByProjectIdAndStatus(projectId, status, pageable)
            : taskRepository.findByProjectId(projectId, pageable);
        return PageResponse.<TaskResponse>builder()
            .items(page.getContent().stream().map(this::toResponse).toList())
            .total(page.getTotalElements()).page(page.getNumber()+1)
            .pageSize(page.getSize()).totalPages(page.getTotalPages()).build(); }

    @Override @Transactional
    public TaskResponse update(Long id, TaskRequest req, String email) {
        Task t = getTask(id); checkProjectOwner(t.getProject(), email);
        if (req.getTitle() != null) t.setTitle(req.getTitle());
        if (req.getDescription() != null) t.setDescription(req.getDescription());
        if (req.getStatus() != null) t.setStatus(req.getStatus());
        if (req.getPriority() != null) t.setPriority(req.getPriority());
        if (req.getDueDate() != null) t.setDueDate(req.getDueDate());
        if (req.getAssigneeId() != null) {
            t.setAssignee(userRepository.findById(req.getAssigneeId())
                .orElseThrow(() -> AppException.notFound("Assignee not found"))); }
        return toResponse(taskRepository.save(t)); }

    @Override @Transactional
    public void delete(Long id, String email) {
        Task t = getTask(id); checkProjectOwner(t.getProject(), email); t.softDelete(); taskRepository.save(t); }

    private Task getTask(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> AppException.notFound("Task not found")); }
    private Project getProjectAndCheck(Long projectId, String email) {
        Project p = projectRepository.findById(projectId).orElseThrow(() -> AppException.notFound("Project not found"));
        checkProjectOwner(p, email); return p; }
    private void checkProjectOwner(Project p, String email) {
        if (!p.getOwner().getEmail().equals(email)) throw AppException.forbidden("Access denied"); }
    private TaskResponse toResponse(Task t) {
        return TaskResponse.builder().id(t.getId()).title(t.getTitle()).description(t.getDescription())
            .status(t.getStatus()).priority(t.getPriority()).projectId(t.getProject().getId())
            .assigneeId(t.getAssignee()!=null?t.getAssignee().getId():null)
            .assigneeName(t.getAssignee()!=null?t.getAssignee().getFullName():null)
            .dueDate(t.getDueDate()).createdAt(t.getCreatedAt()).updatedAt(t.getUpdatedAt()).build(); }
}
