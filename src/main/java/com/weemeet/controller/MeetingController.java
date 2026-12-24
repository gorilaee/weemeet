package com.weemeet.controller;

import com.weemeet.model.MeetingSession;
import com.weemeet.model.User;
import com.weemeet.repository.MeetingSessionRepository;
import com.weemeet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.Optional;

@Controller
public class MeetingController {

    @Autowired
    private MeetingSessionRepository meetingSessionRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/meetings/start")
    public String startMeeting(@RequestParam(required = false) Long moderatorId) {
        Optional<MeetingSession> active = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE);
        if (!active.isPresent()) {
            MeetingSession session = new MeetingSession();
            session.setStartTime(LocalDateTime.now());
            session.setStatus(MeetingSession.SessionStatus.ACTIVE);
            if (moderatorId != null) {
                userRepository.findById(moderatorId).ifPresent(session::setModerator);
            } else {
                // Default to first user or moderator role if available
                userRepository.findAll().stream().findFirst().ifPresent(session::setModerator);
            }
            meetingSessionRepository.save(session);
        }
        return "redirect:/";
    }

    @PostMapping("/meetings/end")
    public String endMeeting() {
        Optional<MeetingSession> active = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE);
        if (active.isPresent()) {
            MeetingSession session = active.get();
            session.setEndTime(LocalDateTime.now());
            session.setStatus(MeetingSession.SessionStatus.CLOSED);
            meetingSessionRepository.save(session);
        }
        return "redirect:/";
    }

    @org.springframework.web.bind.annotation.GetMapping("/meetings/api/status")
    @org.springframework.web.bind.annotation.ResponseBody
    public java.util.Map<String, Object> getMeetingStatus() {
        Optional<MeetingSession> activeSession = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE);
        java.util.Map<String, Object> res = new java.util.HashMap<>();
        if (activeSession.isPresent() && activeSession.get().getStatus() == MeetingSession.SessionStatus.ACTIVE) {
            MeetingSession session = activeSession.get();
            res.put("active", true);
            long epoch = session.getStartTime() != null ? session.getStartTime().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() : 0L;
            res.put("startTimeEpoch", epoch);
        } else {
            res.put("active", false);
            res.put("startTimeEpoch", 0L);
        }
        return res;
    }
}
