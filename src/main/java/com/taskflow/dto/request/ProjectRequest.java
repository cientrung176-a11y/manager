package com.taskflow.dto.request;
import com.taskflow.enums.ProjectStatus;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class ProjectRequest {
    @NotBlank @Size(max=200) private String name;
    private String description;
    private ProjectStatus status;
}
