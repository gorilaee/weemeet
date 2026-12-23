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
}
