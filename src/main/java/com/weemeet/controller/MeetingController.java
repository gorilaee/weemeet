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

import com.weemeet.model.ModeratorRequest;
import com.weemeet.repository.ModeratorRequestRepository;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MeetingController {

    @Autowired
    private MeetingSessionRepository meetingSessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModeratorRequestRepository moderatorRequestRepository;

    @Autowired
    private com.weemeet.service.EmailService emailService;

    @Autowired
    private com.weemeet.repository.TaskRepository taskRepository;

    @PostMapping("/meetings/request-start")
    public String requestMeetingStart(RedirectAttributes redirectAttributes) {
        boolean hasPending = moderatorRequestRepository.findAll().stream()
                .anyMatch(r -> r.getStatus() == ModeratorRequest.RequestStatus.PENDING);

        if (!hasPending) {
            ModeratorRequest req = new ModeratorRequest();
            req.setUser(null);
            req.setToken(java.util.UUID.randomUUID().toString());
            req.setStatus(ModeratorRequest.RequestStatus.PENDING);
            req.setRequestedAt(LocalDateTime.now());
            moderatorRequestRepository.save(req);

            String approvalLink = "http://localhost:8080/weemeet/moderator/approve?token=" + req.getToken();
            String subject = "Meeting Start Approval Request";
            String body = "A meeting start has been requested from the dashboard and requires Head of Department approval.\n\n" +
                    "Click the link below to approve and generate the meeting token:\n" + approvalLink;

            emailService.sendEmail("head.dept@weemeet.internal", subject, body);

            redirectAttributes.addFlashAttribute("successMessage", "Approval request sent to Head of Department. Check email for approval link.");
        }
        return "redirect:/";
    }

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

    @PostMapping("/meetings/start-with-token")
    public String startMeetingWithToken(@RequestParam String token, javax.servlet.http.HttpSession session, RedirectAttributes redirectAttributes) {
        Optional<ModeratorRequest> reqOpt = moderatorRequestRepository.findByToken(token);
        if (reqOpt.isPresent() && reqOpt.get().getStatus() == ModeratorRequest.RequestStatus.APPROVED) {
            ModeratorRequest req = reqOpt.get();
            Optional<MeetingSession> active = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE);
            if (!active.isPresent()) {
                MeetingSession mSession = new MeetingSession();
                mSession.setStartTime(LocalDateTime.now());
                mSession.setStatus(MeetingSession.SessionStatus.ACTIVE);
                mSession.setModerator(null);

                meetingSessionRepository.save(mSession);

                req.setStatus(ModeratorRequest.RequestStatus.USED);
                moderatorRequestRepository.save(req);

                session.setAttribute("isModerator", true);

                redirectAttributes.addFlashAttribute("successMessage", "Meeting successfully started via meeting token!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "A meeting session is already active.");
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid, expired, or already used meeting token.");
        }
        return "redirect:/";
    }

    @PostMapping("/meetings/cancel-request")
    public String cancelRequest(RedirectAttributes redirectAttributes) {
        java.util.List<ModeratorRequest> pendingRequests = moderatorRequestRepository.findAll().stream()
                .filter(r -> r.getStatus() == ModeratorRequest.RequestStatus.PENDING)
                .collect(java.util.stream.Collectors.toList());
        for (ModeratorRequest req : pendingRequests) {
            req.setStatus(ModeratorRequest.RequestStatus.REJECTED);
            moderatorRequestRepository.save(req);
        }
        redirectAttributes.addFlashAttribute("successMessage", "Meeting start approval request cancelled.");
        return "redirect:/";
    }

    @PostMapping("/meetings/end")
    public String endMeeting(javax.servlet.http.HttpSession session) {
        Optional<MeetingSession> active = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE);
        if (active.isPresent()) {
            MeetingSession mSession = active.get();
            mSession.setEndTime(LocalDateTime.now());
            mSession.setStatus(MeetingSession.SessionStatus.CLOSED);
            meetingSessionRepository.save(mSession);
        }
        session.removeAttribute("isModerator");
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
        java.util.List<com.weemeet.model.Task> allTasks = taskRepository.findAll();
        long maxUpdatedAtEpoch = 0L;
        for (com.weemeet.model.Task t : allTasks) {
            if (t.getUpdatedAt() != null) {
                long epoch = t.getUpdatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                if (epoch > maxUpdatedAtEpoch) {
                    maxUpdatedAtEpoch = epoch;
                }
            }
        }
        res.put("taskCount", allTasks.size());
        res.put("maxUpdatedAtEpoch", maxUpdatedAtEpoch);
        return res;
    }
}
