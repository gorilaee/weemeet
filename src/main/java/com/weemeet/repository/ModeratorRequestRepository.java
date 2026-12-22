package com.weemeet.repository;

import com.weemeet.model.ModeratorRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ModeratorRequestRepository extends JpaRepository<ModeratorRequest, Long> {
    Optional<ModeratorRequest> findByToken(String token);
}
