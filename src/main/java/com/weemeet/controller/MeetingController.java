package com.weemeet.controller;

import com.weemeet.model.MeetingSession;
import com.weemeet.model.MeetingAuditLog;
import com.weemeet.model.ModeratorRequest;
import com.weemeet.model.Task;
import com.weemeet.repository.MeetingSessionRepository;
import com.weemeet.repository.MeetingAuditLogRepository;
import com.weemeet.repository.UserRepository;
import com.weemeet.repository.ModeratorRequestRepository;
import com.weemeet.repository.TaskRepository;
import com.weemeet.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class MeetingController {

    @Autowired
    private MeetingSessionRepository meetingSessionRepository;

    @Autowired
    private MeetingAuditLogRepository meetingAuditLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModeratorRequestRepository moderatorRequestRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private com.weemeet.repository.MailConfigRepository mailConfigRepository;

    @PostMapping("/meetings/request-start")
    public String requestMeetingStart(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        boolean hasPending = moderatorRequestRepository.findAll().stream()
                .anyMatch(r -> r.getStatus() == ModeratorRequest.RequestStatus.PENDING);

        if (!hasPending) {
            ModeratorRequest req = new ModeratorRequest();
            req.setUser(null);
            req.setToken(UUID.randomUUID().toString());
            req.setStatus(ModeratorRequest.RequestStatus.PENDING);
            req.setRequestedAt(LocalDateTime.now());
            moderatorRequestRepository.save(req);

            Optional<com.weemeet.model.MailConfig> configOpt = mailConfigRepository.findAll().stream().findFirst();
            String baseUrl = null;
            String headDeptEmail = "head.dept@weemeet.internal";

            if (configOpt.isPresent()) {
                com.weemeet.model.MailConfig cfg = configOpt.get();
                if (cfg.getAppBaseUrl() != null && !cfg.getAppBaseUrl().isEmpty()) {
                    baseUrl = cfg.getAppBaseUrl();
                }
                if (cfg.getHeadDeptEmail() != null && !cfg.getHeadDeptEmail().isEmpty()) {
                    headDeptEmail = cfg.getHeadDeptEmail();
                }
            }

            if (baseUrl == null || baseUrl.isEmpty()) {
                baseUrl = request.getScheme() + "://" + request.getServerName() +
                          (request.getServerPort() == 80 || request.getServerPort() == 443 ? "" : ":" + request.getServerPort()) +
                          request.getContextPath();
            }

            String approvalLink = baseUrl + "/moderator/approve?token=" + req.getToken();
            String subject = "Meeting Start Approval Request";
            String body = "A meeting start has been requested from the dashboard and requires Head of Department approval.\n\n" +
                    "Click the link below to approve and generate the meeting token:\n" + approvalLink;

            emailService.sendEmail(headDeptEmail, subject, body);

            // Log audit
            MeetingAuditLog log = new MeetingAuditLog();
            log.setAction("MEETING_REQUESTED");
            log.setDetails("Meeting start requested and approval email dispatched to Head of Department.");
            meetingAuditLogRepository.save(log);

            redirectAttributes.addFlashAttribute("successMessage", "Approval request sent to Head of Department. Check email for approval link.");
        }
        return "redirect:/";
    }

    @PostMapping("/meetings/start-with-token")
    public String startMeetingWithToken(@RequestParam String token, HttpSession session, RedirectAttributes redirectAttributes) {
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

                // Log audit
                MeetingAuditLog log = new MeetingAuditLog();
                log.setAction("MEETING_STARTED");
                log.setDetails("Meeting session started successfully using token verification.");
                meetingAuditLogRepository.save(log);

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
        List<ModeratorRequest> pendingRequests = moderatorRequestRepository.findAll().stream()
                .filter(r -> r.getStatus() == ModeratorRequest.RequestStatus.PENDING)
                .collect(Collectors.toList());
        for (ModeratorRequest req : pendingRequests) {
            req.setStatus(ModeratorRequest.RequestStatus.REJECTED);
            moderatorRequestRepository.save(req);
        }

        MeetingAuditLog log = new MeetingAuditLog();
        log.setAction("MEETING_REQUEST_CANCELLED");
        log.setDetails("Pending meeting start approval request was cancelled.");
        meetingAuditLogRepository.save(log);

        redirectAttributes.addFlashAttribute("successMessage", "Meeting start approval request cancelled.");
        return "redirect:/";
    }

    @PostMapping("/meetings/end")
    public String endMeeting(HttpSession session) {
        Optional<MeetingSession> active = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE);
        if (active.isPresent()) {
            MeetingSession mSession = active.get();
            LocalDateTime now = LocalDateTime.now();
            mSession.setEndTime(now);
            mSession.setStatus(MeetingSession.SessionStatus.CLOSED);
            if (mSession.getStartTime() != null) {
                long seconds = Duration.between(mSession.getStartTime(), now).getSeconds();
                mSession.setDurationSeconds(seconds);
            }
            meetingSessionRepository.save(mSession);

            MeetingAuditLog log = new MeetingAuditLog();
            log.setAction("MEETING_ENDED");
            log.setDetails("Meeting session ended. Duration: " + mSession.getFormattedDuration());
            meetingAuditLogRepository.save(log);
        }
        session.removeAttribute("isModerator");
        return "redirect:/";
    }

    @GetMapping("/meetings/history")
    public String meetingHistory(Model model) {
        List<MeetingSession> pastSessions = meetingSessionRepository.findAll().stream()
                .sorted(Comparator.comparing(MeetingSession::getId).reversed())
                .collect(Collectors.toList());
        List<MeetingAuditLog> auditLogs = meetingAuditLogRepository.findAll().stream()
                .sorted(Comparator.comparing(MeetingAuditLog::getId).reversed())
                .collect(Collectors.toList());

        model.addAttribute("pastSessions", pastSessions);
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("activeTab", "history");
        return "history";
    }

    @GetMapping("/meetings/history/{id}")
    public String meetingSessionDetail(@PathVariable Long id, Model model) {
        Optional<MeetingSession> sessionOpt = meetingSessionRepository.findById(id);
        if (!sessionOpt.isPresent()) {
            return "redirect:/meetings/history";
        }
        MeetingSession meetingSession = sessionOpt.get();
        List<MeetingAuditLog> auditLogs = meetingAuditLogRepository.findAll().stream()
                .filter(log -> log.getCreatedAt() != null &&
                        (meetingSession.getStartTime() == null || !log.getCreatedAt().isBefore(meetingSession.getStartTime())) &&
                        (meetingSession.getEndTime() == null || !log.getCreatedAt().isAfter(meetingSession.getEndTime())))
                .sorted(Comparator.comparing(MeetingAuditLog::getId).reversed())
                .collect(Collectors.toList());

        List<MeetingAuditLog> taskAuditLogs = auditLogs.stream()
                .filter(log -> log.getAction() != null && log.getAction().startsWith("TASK_"))
                .collect(Collectors.toList());

        LocalDateTime now = LocalDateTime.now();
        String reportFilename = "WeeMeet - Meeting Details #" + meetingSession.getId() + " - " + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        model.addAttribute("meetingSession", meetingSession);
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("taskAuditLogs", taskAuditLogs);
        model.addAttribute("reportFilename", reportFilename);
        model.addAttribute("activeTab", "history");
        return "meeting-detail";
    }

    @GetMapping("/meetings/export/report")
    public String exportReport(Model model) {
        List<MeetingSession> pastSessions = meetingSessionRepository.findAll();
        List<Task> tasks = taskRepository.findAll().stream()
                .sorted(Comparator.comparing((Task t) -> t.getUser() != null ? t.getUser().getName() : "")
                        .thenComparing(Task::getTaskNumber))
                .collect(Collectors.toList());
        model.addAttribute("pastSessions", pastSessions);
        model.addAttribute("tasks", tasks);
        LocalDateTime now = LocalDateTime.now();
        model.addAttribute("generatedAt", now);
        model.addAttribute("reportFilename", "WeeMeet - Executive Progress Report - " + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        return "report-print";
    }

    @GetMapping("/meetings/export/csv")
    public void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        String csvFilename = "WeeMeet - Executive Progress Report - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv";
        response.setHeader("Content-Disposition", "attachment; filename=\"" + csvFilename + "\"");

        StringBuilder sb = new StringBuilder();
        sb.append("PIC Name,Task #,Task Title,Progress Note,Task Status,Last Update\n");

        List<Task> tasks = taskRepository.findAll().stream()
                .sorted(Comparator.comparing((Task t) -> t.getUser() != null ? t.getUser().getName() : "")
                        .thenComparing(Task::getTaskNumber))
                .collect(Collectors.toList());

        for (Task t : tasks) {
            sb.append("\"").append(t.getUser() != null ? t.getUser().getName().replace("\"", "\"\"") : "Unassigned").append("\",");
            sb.append(t.getTaskNumber()).append(",");
            sb.append("\"").append(t.getTitle() != null ? t.getTitle().replace("\"", "\"\"") : "").append("\",");
            sb.append("\"").append(t.getNotes() != null ? t.getNotes().replace("\"", "\"\"").replace("\n", " ") : "-").append("\",");
            sb.append("\"").append(t.getStatus() != null ? t.getStatus() : "").append("\",");
            sb.append("\"").append(t.getUpdatedAt() != null ? t.getUpdatedAt().toString() : "-").append("\"\n");
        }
        response.getWriter().write(sb.toString());
    }

    @GetMapping("/meetings/api/status")
    @ResponseBody
    public Map<String, Object> getMeetingStatus() {
        Optional<MeetingSession> activeSession = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE);
        Map<String, Object> res = new HashMap<>();
        if (activeSession.isPresent() && activeSession.get().getStatus() == MeetingSession.SessionStatus.ACTIVE) {
            MeetingSession session = activeSession.get();
            res.put("active", true);
            long epoch = session.getStartTime() != null ? session.getStartTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() : 0L;
            res.put("startTimeEpoch", epoch);
        } else {
            res.put("active", false);
            res.put("startTimeEpoch", 0L);
        }
        List<Task> allTasks = taskRepository.findAll();
        long maxUpdatedAtEpoch = 0L;
        for (Task t : allTasks) {
            if (t.getUpdatedAt() != null) {
                long epoch = t.getUpdatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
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
