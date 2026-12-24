package com.company.helpdesk.dto;

import java.util.Map;

import com.company.helpdesk.enums.TicketPriority;
import com.company.helpdesk.enums.TicketStatus;

public record DashboardSummary(
        long total,
        Map<TicketStatus, Long> byStatus,
        Map<TicketPriority, Long> byPriority
) {}