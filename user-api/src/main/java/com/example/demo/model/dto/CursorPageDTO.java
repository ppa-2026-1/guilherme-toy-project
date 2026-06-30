package com.example.demo.model.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CursorPageDTO(
    List<VulnerabilityReportDTO> content,
    int size,
    LocalDateTime nextCursor,
    Integer nextCursorId,
    boolean hasMore
) {}
