package com.weemeet.controller;

import com.weemeet.model.MeetingSession;
import com.weemeet.model.MeetingAuditLog;
import com.weemeet.model.Task;
import com.weemeet.model.TaskStatus;
import com.weemeet.model.User;
import com.weemeet.repository.MeetingSessionRepository;
import com.weemeet.repository.MeetingAuditLogRepository;
import com.weemeet.repository.TaskRepository;
import com.weemeet.repository.TaskStatusRepository;
import com.weemeet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.weemeet.model.ModeratorRequest;
import com.weemeet.repository.ModeratorRequestRepository;

@Controller
@RequestMapping("/")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskStatusRepository taskStatusRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MeetingSessionRepository meetingSessionRepository;

    @Autowired
    private MeetingAuditLogRepository meetingAuditLogRepository;

    @Autowired
    private ModeratorRequestRepository moderatorRequestRepository;

    private void enrichTasks(List<Task> tasks) {
        List<TaskStatus> statuses = taskStatusRepository.findAll();
        Map<String, TaskStatus> statusMap = statuses.stream()
                .collect(Collectors.toMap(s -> s.getCode().toUpperCase().trim(), s -> s, (s1, s2) -> s1));
        for (Task t : tasks) {
            TaskStatus ts = null;
            if (t.getStatus() != null) {
                String val = t.getStatus().toUpperCase().trim();
                ts = statusMap.get(val);
                if (ts == null) {
                    for (TaskStatus s : statuses) {
                        if (s.getName() != null && s.getName().equalsIgnoreCase(t.getStatus().trim())) {
                            ts = s;
                            break;
                        }
                    }
                }
            }
            if (ts != null) {
                t.setStatusName(ts.getName());
                t.setStatusBadgeStyle(ts.getBadgeStyle() != null ? ts.getBadgeStyle() : "bg-secondary text-white");
            } else {
                t.setStatusName(t.getStatus() != null ? t.getStatus() : "TODO");
                t.setStatusBadgeStyle("bg-secondary text-white");
            }
        }
    }

    @GetMapping
    public String index(@RequestParam(required = false) Long picId,
                        @RequestParam(required = false) String status,
                        javax.servlet.http.HttpSession session,
                        Model model) {
        List<User> users = userRepository.findAll();
        List<Task> tasks;
        User selectedUser = null;

        if (picId != null && status != null && !status.isEmpty()) {
            selectedUser = userRepository.findById(picId).orElse(null);
            if (selectedUser != null) {
                tasks = taskRepository.findByUserAndStatusOrderByTaskNumberAsc(selectedUser, status);
            } else {
                tasks = taskRepository.findByStatusOrderByUser_NameAscTaskNumberAsc(status);
            }
        } else if (picId != null) {
            selectedUser = userRepository.findById(picId).orElse(null);
            if (selectedUser != null) {
                tasks = taskRepository.findByUserOrderByTaskNumberAsc(selectedUser);
            } else {
                tasks = taskRepository.findAllByOrderByUser_NameAscTaskNumberAsc();
            }
        } else if (status != null && !status.isEmpty()) {
            tasks = taskRepository.findByStatusOrderByUser_NameAscTaskNumberAsc(status);
        } else {
            tasks = taskRepository.findAllByOrderByUser_NameAscTaskNumberAsc();
        }

        enrichTasks(tasks);

        Map<String, List<Task>> tasksByStatus = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getStatus() != null ? t.getStatus() : "TODO"));

        Map<User, Map<String, List<Task>>> tasksByUserAndStatus = new java.util.LinkedHashMap<>();
        for (User u : users) {
            List<Task> uTasks = taskRepository.findByUserOrderByTaskNumberAsc(u);
            enrichTasks(uTasks);
            Map<String, List<Task>> uByStatus = uTasks.stream()
                    .collect(Collectors.groupingBy(t -> t.getStatus() != null ? t.getStatus() : "TODO"));
            tasksByUserAndStatus.put(u, uByStatus);
        }

        Map<Long, Integer> nextTaskNumbers = new java.util.HashMap<>();
        for (User u : users) {
            List<Task> uTasks = taskRepository.findByUserOrderByTaskNumberAsc(u);
            int maxNum = uTasks.stream().mapToInt(Task::getTaskNumber).max().orElse(0);
            nextTaskNumbers.put(u.getId(), maxNum + 1);
        }

        Optional<MeetingSession> activeSession = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE);
        model.addAttribute("activeSession", activeSession.orElse(null));
        if (activeSession.isPresent() && activeSession.get().getStartTime() != null) {
            model.addAttribute("activeStartTimeEpoch", activeSession.get().getStartTime().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli());
        }

        Boolean isModerator = (Boolean) session.getAttribute("isModerator");
        model.addAttribute("isModerator", isModerator != null && isModerator);

        List<Task> allTasksForSync = taskRepository.findAll();
        long maxUpdatedAtEpoch = 0L;
        for (Task t : allTasksForSync) {
            if (t.getUpdatedAt() != null) {
                long epoch = t.getUpdatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                if (epoch > maxUpdatedAtEpoch) {
                    maxUpdatedAtEpoch = epoch;
                }
            }
        }
        model.addAttribute("initialTaskCount", allTasksForSync.size());
        model.addAttribute("initialMaxUpdatedAtEpoch", maxUpdatedAtEpoch);

        boolean hasPendingRequest = moderatorRequestRepository.findAll().stream()
                .anyMatch(r -> r.getStatus() == ModeratorRequest.RequestStatus.PENDING);
        model.addAttribute("hasPendingRequest", hasPendingRequest);

        boolean hasPendingModeratorRequest = false;
        if (selectedUser != null) {
            final Long userId = selectedUser.getId();
            hasPendingModeratorRequest = moderatorRequestRepository.findAll().stream()
                    .anyMatch(r -> r.getUser() != null && r.getUser().getId().equals(userId) && r.getStatus() == ModeratorRequest.RequestStatus.PENDING);
        }
        model.addAttribute("hasPendingModeratorRequest", hasPendingModeratorRequest);

        model.addAttribute("tasks", tasks);
        model.addAttribute("tasksByStatus", tasksByStatus);
        model.addAttribute("tasksByUserAndStatus", tasksByUserAndStatus);
        model.addAttribute("users", users);
        model.addAttribute("selectedUser", selectedUser);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", taskStatusRepository.findAllByOrderByDisplayOrderAsc());
        model.addAttribute("nextTaskNumbers", nextTaskNumbers);
        model.addAttribute("newTask", new Task());
        model.addAttribute("newUser", new User());
        model.addAttribute("newStatus", new TaskStatus());
        return "index";
    }

    @PostMapping("/statuses/save")
    public String saveStatus(@ModelAttribute TaskStatus taskStatus) {
        if (taskStatus.getCode() != null) {
            taskStatus.setCode(taskStatus.getCode().toUpperCase().trim().replace(" ", "_"));
        }
        if (taskStatus.getName() == null || taskStatus.getName().isEmpty()) {
            taskStatus.setName(taskStatus.getCode());
        }
        if (taskStatus.getBadgeStyle() == null || taskStatus.getBadgeStyle().isEmpty() || taskStatus.getBadgeStyle().contains("zinc")) {
            taskStatus.setBadgeStyle("bg-secondary text-white");
        }
        if (taskStatus.getDisplayOrder() == null) {
            taskStatus.setDisplayOrder(10);
        }
        taskStatusRepository.save(taskStatus);
        return "redirect:/";
    }

    @PostMapping("/tasks/save")
    public String saveTask(@ModelAttribute Task task, @RequestParam Long userId, javax.servlet.http.HttpSession session, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        Boolean isModerator = (Boolean) session.getAttribute("isModerator");
        boolean isActive = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE).isPresent();
        if (!isActive || isModerator == null || !isModerator) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Only the active meeting moderator can add, edit, or delete tasks.");
            return "redirect:/?picId=" + userId;
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Invalid user ID"));
        task.setUser(user);
        taskRepository.save(task);

        MeetingAuditLog log = new MeetingAuditLog();
        log.setAction("TASK_CREATED");
        log.setDetails("PIC " + user.getName() + " — Task #" + task.getTaskNumber() + ": " + task.getTitle() + " — Added with status " + task.getStatus());
        meetingAuditLogRepository.save(log);

        return "redirect:/?picId=" + userId;
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user) {
        userRepository.save(user);
        return "redirect:/";
    }

    @PostMapping("/tasks/update-status")
    public String updateTaskStatus(@RequestParam Long taskId,
                                   @RequestParam String status,
                                   @RequestParam(required = false) String notes,
                                   @RequestParam(required = false) Long redirectPicId,
                                   javax.servlet.http.HttpSession session,
                                   org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        Boolean isModerator = (Boolean) session.getAttribute("isModerator");
        boolean isActive = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE).isPresent();
        if (!isActive || isModerator == null || !isModerator) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Only the active meeting moderator can add, edit, or delete tasks.");
            String redirect = "/";
            if (redirectPicId != null) {
                redirect += "?picId=" + redirectPicId;
            }
            return "redirect:" + redirect;
        }
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new IllegalArgumentException("Invalid task ID"));
        task.setStatus(status);
        if (notes != null) {
            task.setNotes(notes);
        }
        taskRepository.save(task);

        MeetingAuditLog log = new MeetingAuditLog();
        log.setAction("TASK_STATUS_UPDATED");
        log.setDetails("PIC " + (task.getUser() != null ? task.getUser().getName() : "Unknown") + " — Task #" + task.getTaskNumber() + ": " + task.getTitle() + " — Status moved to " + status + (notes != null && !notes.isEmpty() ? " (Notes: " + notes + ")" : ""));
        meetingAuditLogRepository.save(log);

        String redirect = "/";
        if (redirectPicId != null) {
            redirect += "?picId=" + redirectPicId;
        }
        return "redirect:" + redirect;
    }

    @PostMapping("/tasks/update")
    public String updateTask(@RequestParam Long taskId,
                             @RequestParam String title,
                             @RequestParam String status,
                             @RequestParam(required = false) String notes,
                             @RequestParam(required = false) Long redirectPicId,
                             javax.servlet.http.HttpSession session,
                             org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        Boolean isModerator = (Boolean) session.getAttribute("isModerator");
        boolean isActive = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE).isPresent();
        if (!isActive || isModerator == null || !isModerator) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Only the active meeting moderator can add, edit, or delete tasks.");
            String redirect = "/";
            if (redirectPicId != null) {
                redirect += "?picId=" + redirectPicId;
            }
            return "redirect:" + redirect;
        }
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new IllegalArgumentException("Invalid task ID"));
        task.setTitle(title);
        task.setStatus(status);
        task.setNotes(notes);
        taskRepository.save(task);

        MeetingAuditLog log = new MeetingAuditLog();
        log.setAction("TASK_UPDATED");
        log.setDetails("PIC " + (task.getUser() != null ? task.getUser().getName() : "Unknown") + " — Task #" + task.getTaskNumber() + " — Edited task: " + task.getTitle() + " (Status: " + status + ")");
        meetingAuditLogRepository.save(log);

        String redirect = "/";
        if (redirectPicId != null) {
            redirect += "?picId=" + redirectPicId;
        }
        return "redirect:" + redirect;
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id, @RequestParam(required = false) Long redirectPicId, javax.servlet.http.HttpSession session, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        Boolean isModerator = (Boolean) session.getAttribute("isModerator");
        boolean isActive = meetingSessionRepository.findByStatus(MeetingSession.SessionStatus.ACTIVE).isPresent();
        if (!isActive || isModerator == null || !isModerator) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Only the active meeting moderator can add, edit, or delete tasks.");
            String redirect = "/";
            if (redirectPicId != null) {
                redirect += "?picId=" + redirectPicId;
            }
            return "redirect:" + redirect;
        }
        Optional<Task> taskOpt = taskRepository.findById(id);
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            MeetingAuditLog log = new MeetingAuditLog();
            log.setAction("TASK_DELETED");
            log.setDetails("PIC " + (task.getUser() != null ? task.getUser().getName() : "Unknown") + " — Task #" + task.getTaskNumber() + ": " + task.getTitle() + " — Deleted task");
            meetingAuditLogRepository.save(log);
        }
        taskRepository.deleteById(id);
        String redirect = "/";
        if (redirectPicId != null) {
            redirect += "?picId=" + redirectPicId;
        }
        return "redirect:" + redirect;
    }
}
