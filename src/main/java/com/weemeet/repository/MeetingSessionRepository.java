package com.weemeet.repository;

import com.weemeet.model.MeetingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MeetingSessionRepository extends JpaRepository<MeetingSession, Long> {
    Optional<MeetingSession> findByStatus(MeetingSession.SessionStatus status);
}
