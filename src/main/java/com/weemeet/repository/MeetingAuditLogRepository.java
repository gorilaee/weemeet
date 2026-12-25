package com.weemeet.repository;

import com.weemeet.model.MeetingAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MeetingAuditLogRepository extends JpaRepository<MeetingAuditLog, Long> {
}
