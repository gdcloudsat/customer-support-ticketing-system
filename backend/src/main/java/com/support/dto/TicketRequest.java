package com.support.dto;

import com.support.model.Priority;
import com.support.model.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketRequest {
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private Long agentId;
}
