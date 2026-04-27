package com.support.dto;

import com.support.model.Priority;
import com.support.model.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketResponse {
    private Long id;
    private String title;
    private String description;
    private Status status;
    private Priority priority;
    private String customerName;
    private String agentName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
