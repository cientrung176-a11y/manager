package com.taskflow.dto.response;
import com.taskflow.enums.TaskPriority; import com.taskflow.enums.TaskStatus;
import lombok.Builder; import lombok.Data;
import java.time.Instant;
@Data @Builder
public class TaskResponse {
    private Long id, projectId, assigneeId;
    private String title, description, assigneeName;
    private TaskStatus status;
    private TaskPriority priority;
    private Instant dueDate, createdAt, updatedAt;
}
