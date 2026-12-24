package com.company.helpdesk.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import com.company.helpdesk.dto.PageResponse;
import com.company.helpdesk.enums.TicketPriority;
import com.company.helpdesk.enums.TicketStatus;

import com.company.helpdesk.dto.AssignRequest;
import com.company.helpdesk.dto.CommentRequest;
import com.company.helpdesk.dto.CommentResponse;
import com.company.helpdesk.dto.StatusRequest;
import com.company.helpdesk.dto.TicketRequest;
import com.company.helpdesk.dto.TicketResponse;
import com.company.helpdesk.dto.TicketUpdateRequest;
import com.company.helpdesk.service.TicketService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // ---------- Tickets ----------

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)                     // 201 instead of 200
    public TicketResponse create(@Valid @RequestBody TicketRequest request) {
        return ticketService.create(request);
    }

    @GetMapping
    public PageResponse<TicketResponse> list(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) Long assignedTo,
            @RequestParam(required = false) Long createdBy,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ticketService.findAll(status, priority, assignedTo, createdBy, search, pageable);
    }

    @GetMapping("/{id}")
    public TicketResponse get(@PathVariable Long id) {
        return ticketService.findById(id);
    }

    @PutMapping("/{id}")
    public TicketResponse update(@PathVariable Long id, @Valid @RequestBody TicketUpdateRequest request) {
        return ticketService.update(id, request);
    }

    // PATCH = change just one part of the ticket
    @PatchMapping("/{id}/assign")
    public TicketResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) {
        return ticketService.assign(id, request.assignedTo());
    }

    @PatchMapping("/{id}/status")
    public TicketResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return ticketService.changeStatus(id, request.status());
    }

    // ---------- Comments ----------

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        return ticketService.addComment(id, request);
    }

    @GetMapping("/{id}/comments")
    public List<CommentResponse> getComments(@PathVariable Long id) {
        return ticketService.getComments(id);
    }
}

