package com.taskflow.dto.request;
import com.taskflow.enums.TaskPriority;
import com.taskflow.enums.TaskStatus;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.Instant;
@Data
public class TaskRequest {
    @NotBlank @Size(max=300) private String title;
    private String description;
    private TaskPriority priority;
    private TaskStatus status;
    private Instant dueDate;
    private Long assigneeId;
}
