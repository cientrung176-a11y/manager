package com.taskflow.controller;
import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.response.*;
import com.taskflow.enums.TaskStatus;
import com.taskflow.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1") @RequiredArgsConstructor
@Tag(name="Tasks") @SecurityRequirement(name="bearerAuth")
public class TaskController {
    private final TaskService taskService;
    @GetMapping("/projects/{projectId}/tasks") @Operation(summary="Danh sách task")
    public ResponseEntity<PageResponse<TaskResponse>> list(@PathVariable Long projectId,
        @RequestParam(required=false) TaskStatus status,
        @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int size,
        @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(taskService.listByProject(projectId,status,
            PageRequest.of(page-1,size,Sort.by("createdAt").descending()),user.getUsername())); }
    @PostMapping("/projects/{projectId}/tasks") @Operation(summary="Tạo task")
    public ResponseEntity<TaskResponse> create(@PathVariable Long projectId,
        @Valid @RequestBody TaskRequest req, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.status(201).body(taskService.create(projectId,req,user.getUsername())); }
    @GetMapping("/tasks/{id}") @Operation(summary="Chi tiết task")
    public ResponseEntity<TaskResponse> getById(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(taskService.getById(id,user.getUsername())); }
    @PatchMapping("/tasks/{id}") @Operation(summary="Cập nhật task")
    public ResponseEntity<TaskResponse> update(@PathVariable Long id,
        @RequestBody TaskRequest req, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(taskService.update(id,req,user.getUsername())); }
    @DeleteMapping("/tasks/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Xóa task")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        taskService.delete(id,user.getUsername()); }
}
