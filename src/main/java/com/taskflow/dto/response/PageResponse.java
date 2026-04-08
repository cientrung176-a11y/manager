package com.taskflow.dto.response;
import lombok.Builder; import lombok.Data;
import java.util.List;
@Data @Builder
public class PageResponse<T> {
    private List<T> items;
    private long total;
    private int page, pageSize, totalPages;
}
