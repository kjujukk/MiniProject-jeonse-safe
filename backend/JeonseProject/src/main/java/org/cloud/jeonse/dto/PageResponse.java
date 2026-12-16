package org.cloud.jeonse.dto;

import java.util.List;

import lombok.Getter;

@Getter
public class PageResponse<T> {

    private final List<T> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    public PageResponse(
            List<T> content,
            int page,
            int size,
            long totalElements) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "잘못된 페이징 요청입니다."
            );
        }

        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = (int) Math.ceil(
            (double) totalElements / size
        );
    }
}