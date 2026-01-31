package ru.falcons.request.service;

import ru.falcons.request.dto.CreateRequestDto;
import ru.falcons.request.dto.RequestResponse;
import ru.falcons.request.entity.RequestStatus;

import java.util.List;

public interface RequestService {
    RequestResponse create(CreateRequestDto request, Long requesterId);

    List<RequestResponse> getIncomingRequests(Long userId);

    List<RequestResponse> getOutgoingRequests(Long userId);

    RequestResponse changeStatus(Long requestId, RequestStatus newStatus, Long userId);
}