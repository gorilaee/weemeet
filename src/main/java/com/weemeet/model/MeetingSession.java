package com.weemeet.model;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "meeting_sessions")
@Data
public class MeetingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "moderator_id")
    private User moderator;

    @Column(nullable = false)
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long durationSeconds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.ACTIVE;

    @Column(columnDefinition = "TEXT")
    private String summaryNotes;

    public enum SessionStatus {
        ACTIVE,
        CLOSED
    }

    public String getFormattedDuration() {
        if (durationSeconds == null) return "-";
        long hours = durationSeconds / 3600;
        long minutes = (durationSeconds % 3600) / 60;
        long seconds = durationSeconds % 60;
        StringBuilder sb = new StringBuilder();
        if (hours > 0) sb.append(hours).append(" hour").append(hours > 1 ? "s " : " ");
        if (minutes > 0 || hours > 0) sb.append(minutes).append(" minute").append(minutes > 1 ? "s " : " ");
        sb.append(seconds).append(" second").append(seconds != 1 ? "s" : "");
        return sb.toString().trim();
    }
}
