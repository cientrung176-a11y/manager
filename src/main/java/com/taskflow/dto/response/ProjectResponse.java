package com.taskflow.dto.response;
import com.taskflow.enums.ProjectStatus;
import lombok.Builder; import lombok.Data;
import java.time.Instant;
@Data @Builder
public class ProjectResponse {
    private Long id, ownerId;
    private String name, description;
    private ProjectStatus status;
    private long taskCount;
    private Instant createdAt, updatedAt;
}
