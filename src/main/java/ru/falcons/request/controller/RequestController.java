package ru.falcons.request.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.falcons.request.dto.CreateRequestDto;
import ru.falcons.request.dto.RequestResponse;
import ru.falcons.request.entity.RequestStatus;
import ru.falcons.request.service.RequestService;
import ru.falcons.security.LaravelUser;

import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
@Tag(name = "Requests", description = "Operations for service requests (orders)")
public class RequestController {

    private final RequestService requestService;

    @PostMapping
    @Operation(summary = "Create a request for a service")
    public ResponseEntity<RequestResponse> create(
            @Valid @RequestBody CreateRequestDto dto,
            @AuthenticationPrincipal LaravelUser user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestService.create(dto, user.id()));
    }

    @GetMapping("/incoming")
    @Operation(summary = "Get requests for MY services (I am the provider)")
    public ResponseEntity<List<RequestResponse>> getIncoming(@AuthenticationPrincipal LaravelUser user) {
        return ResponseEntity.ok(requestService.getIncomingRequests(user.id()));
    }

    @GetMapping("/outgoing")
    @Operation(summary = "Get requests I made (I am the customer)")
    public ResponseEntity<List<RequestResponse>> getOutgoing(@AuthenticationPrincipal LaravelUser user) {
        return ResponseEntity.ok(requestService.getOutgoingRequests(user.id()));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change request status (Confirm/Reject/Cancel)")
    public ResponseEntity<RequestResponse> changeStatus(
            @PathVariable Long id,
            @RequestParam RequestStatus status,
            @AuthenticationPrincipal LaravelUser user
    ) {
        return ResponseEntity.ok(requestService.changeStatus(id, status, user.id()));
    }
}