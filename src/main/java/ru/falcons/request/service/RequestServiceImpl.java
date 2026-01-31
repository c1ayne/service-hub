package ru.falcons.request.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import ru.falcons.request.dto.CreateRequestDto;
import ru.falcons.request.dto.RequestResponse;
import ru.falcons.request.entity.RequestEntity;
import ru.falcons.request.entity.RequestStatus;
import ru.falcons.request.repository.RequestRepository;
import ru.falcons.service.entity.ServiceEntity;
import ru.falcons.service.repository.ServiceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RequestServiceImpl implements RequestService {

    private final RequestRepository requestRepository;
    private final ServiceRepository serviceRepository;

    @Override
    public RequestResponse create(CreateRequestDto dto, Long requesterId) {
        ServiceEntity service = serviceRepository.findById(dto.serviceId())
                .orElseThrow(() -> new EntityNotFoundException("Service not found"));
        if (service.getOwnerUserId().equals(requesterId)) {
            throw new IllegalArgumentException("You cannot request your own service");
        }

        RequestEntity request = new RequestEntity();
        request.setService(service);
        request.setRequesterId(requesterId);
        request.setMessage(dto.message());
        request.setStatus(RequestStatus.PENDING);

        RequestEntity saved = requestRepository.save(request);
        log.info("Created request {} for service {}", saved.getId(), service.getId());

        return RequestResponse.fromEntity(saved);
    }

    @Override
    public List<RequestResponse> getIncomingRequests(Long userId) {
        return requestRepository.findAllByServiceOwnerId(userId)
                .stream()
                .map(RequestResponse::fromEntity)
                .toList();
    }

    @Override
    public List<RequestResponse> getOutgoingRequests(Long userId) {
        return requestRepository.findAllByRequesterIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(RequestResponse::fromEntity)
                .toList();
    }

    @Override
    public RequestResponse changeStatus(Long requestId, RequestStatus newStatus, Long userId) {
        RequestEntity request = requestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("Request not found"));

        Long serviceOwnerId = request.getService().getOwnerUserId();
        Long requesterId = request.getRequesterId();
        if (newStatus == RequestStatus.CANCELED) {
            if (!requesterId.equals(userId)) {
                throw new AccessDeniedException("Only requester can cancel the request");
            }
        } else if (newStatus == RequestStatus.CONFIRMED || newStatus == RequestStatus.REJECTED) {
            if (!serviceOwnerId.equals(userId)) {
                throw new AccessDeniedException("Only service owner can process the request");
            }
        } else {
            throw new IllegalArgumentException("Invalid status transition");
        }

        request.setStatus(newStatus);
        return RequestResponse.fromEntity(request);
    }
}