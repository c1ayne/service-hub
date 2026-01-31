package ru.falcons.request.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.falcons.request.entity.RequestEntity;

import java.util.List;

@Repository
public interface RequestRepository extends JpaRepository<RequestEntity, Long> {

    List<RequestEntity> findAllByRequesterIdOrderByCreatedAtDesc(Long requesterId);

    @Query("SELECT r FROM RequestEntity r WHERE r.service.ownerUserId = :ownerId ORDER BY r.createdAt DESC")
    List<RequestEntity> findAllByServiceOwnerId(Long ownerId);
}