package com.taskflow.controller;
import com.taskflow.dto.request.ProjectRequest;
import com.taskflow.dto.response.*;
import com.taskflow.service.ProjectService;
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

@RestController @RequestMapping("/api/v1/projects") @RequiredArgsConstructor
@Tag(name="Projects") @SecurityRequirement(name="bearerAuth")
public class ProjectController {
    private final ProjectService projectService;
    @GetMapping @Operation(summary="Danh sách project")
    public ResponseEntity<PageResponse<ProjectResponse>> list(
        @AuthenticationPrincipal UserDetails user,
        @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int size) {
        return ResponseEntity.ok(projectService.listOwned(user.getUsername(),
            PageRequest.of(page-1,size,Sort.by("createdAt").descending()))); }
    @PostMapping @Operation(summary="Tạo project")
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest req,
        @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.status(201).body(projectService.create(req,user.getUsername())); }
    @GetMapping("/{id}") @Operation(summary="Chi tiết project")
    public ResponseEntity<ProjectResponse> getById(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(projectService.getById(id,user.getUsername())); }
    @PatchMapping("/{id}") @Operation(summary="Cập nhật project")
    public ResponseEntity<ProjectResponse> update(@PathVariable Long id,
        @RequestBody ProjectRequest req, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(projectService.update(id,req,user.getUsername())); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Xóa project")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        projectService.delete(id,user.getUsername()); }
}
