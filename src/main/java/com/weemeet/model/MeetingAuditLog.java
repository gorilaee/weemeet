package com.weemeet.model;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "meeting_audit_logs")
@Data
public class MeetingAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String action;

    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getPicName() {
        if (details != null && details.contains("PIC: ")) {
            try {
                String[] parts = details.split(" \\| ");
                if (parts.length > 0 && parts[0].startsWith("PIC: ")) {
                    return parts[0].substring(5).trim();
                }
            } catch (Exception e) {
                // fallback
            }
        }
        return "-";
    }

    public String getTaskNumber() {
        if (details != null && details.contains("Task #")) {
            try {
                String[] parts = details.split(" \\| ");
                for (String p : parts) {
                    if (p.trim().startsWith("Task #")) {
                        return p.trim().substring(6).trim();
                    }
                }
            } catch (Exception e) {
                // fallback
            }
        }
        return "-";
    }

    public String getTaskTitle() {
        if (details != null) {
            try {
                String[] parts = details.split(" \\| ");
                if (parts.length >= 3) {
                    return parts[2].trim();
                }
            } catch (Exception e) {
                // fallback
            }
        }
        return details;
    }

    public String getDetailedChanges() {
        if (details != null) {
            try {
                String[] parts = details.split(" \\| ");
                if (parts.length >= 4) {
                    return parts[3].trim();
                }
            } catch (Exception e) {
                // fallback
            }
        }
        return details;
    }
}
