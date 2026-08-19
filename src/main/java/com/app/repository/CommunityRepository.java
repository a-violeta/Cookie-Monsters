package com.app.repository;

import com.app.model.Community;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Persistence contract for Community, implemented by JpaCommunityRepository.

public interface CommunityRepository {
    Optional<Community> findById(UUID id);
    Optional<Community> findByName(String name);
    Community save(Community community);
    void delete(Community community);
    List<Community> findAll();
    boolean existsByName(String name);
    List<Community> findAllByCommunityUsers_Id(Long userId);
}