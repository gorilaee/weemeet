package com.weemeet.controller;

import com.weemeet.model.ModeratorRequest;
import com.weemeet.model.User;
import com.weemeet.repository.ModeratorRequestRepository;
import com.weemeet.repository.UserRepository;
import com.weemeet.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/moderator")
public class ModeratorController {

    @Autowired
    private ModeratorRequestRepository moderatorRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @PostMapping("/request")
    public String requestModerator(@RequestParam Long userId, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            Optional<ModeratorRequest> existing = moderatorRequestRepository.findAll().stream()
                    .filter(r -> r.getUser() != null && r.getUser().getId().equals(userId) && r.getStatus() == ModeratorRequest.RequestStatus.PENDING)
                    .findFirst();

            if (!existing.isPresent()) {
                ModeratorRequest req = new ModeratorRequest();
                req.setUser(user);
                req.setToken(UUID.randomUUID().toString());
                req.setStatus(ModeratorRequest.RequestStatus.PENDING);
                req.setRequestedAt(LocalDateTime.now());
                moderatorRequestRepository.save(req);

                String approvalLink = "http://localhost:8080/weemeet/moderator/approve?token=" + req.getToken();
                String subject = "Moderator Approval Request: " + user.getName();
                String body = "User " + user.getName() + " (" + user.getEmail() + ") has requested Moderator permissions.\n\n" +
                        "Click the link below to approve:\n" + approvalLink;

                emailService.sendEmail("head.dept@weemeet.internal", subject, body);

                redirectAttributes.addFlashAttribute("successMessage", "Moderator request sent successfully! Approval link generated and dispatched.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "You already have a pending moderator request.");
            }
        }
        return "redirect:/?picId=" + userId;
    }

    @GetMapping("/approve")
    public String approveModerator(@RequestParam String token, Model model) {
        Optional<ModeratorRequest> reqOpt = moderatorRequestRepository.findByToken(token);
        if (reqOpt.isPresent()) {
            ModeratorRequest req = reqOpt.get();
            model.addAttribute("token", req.getToken());
            if (req.getStatus() == ModeratorRequest.RequestStatus.PENDING) {
                req.setStatus(ModeratorRequest.RequestStatus.APPROVED);
                req.setResolvedAt(LocalDateTime.now());
                moderatorRequestRepository.save(req);

                User user = req.getUser();
                if (user != null) {
                    model.addAttribute("approvedUser", user.getName());
                    model.addAttribute("message", "Successfully approved moderator access for " + user.getName() + "!");
                } else {
                    model.addAttribute("approvedUser", "Meeting Start");
                    model.addAttribute("message", "Successfully approved meeting start request! Meeting token generated.");
                }
            } else {
                model.addAttribute("message", "This moderator request has already been processed (Approved).");
            }
        } else {
            model.addAttribute("message", "Invalid or expired moderator approval token.");
        }
        return "admin/approval-result";
    }
}
