package com.weemeet.controller;

import com.weemeet.model.TaskStatus;
import com.weemeet.model.User;
import com.weemeet.repository.TaskRepository;
import com.weemeet.repository.TaskStatusRepository;
import com.weemeet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskStatusRepository taskStatusRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private com.weemeet.repository.MailConfigRepository mailConfigRepository;

    @GetMapping
    public String adminRoot(Model model) {
        model.addAttribute("activeTab", "admin-home");
        return "admin/index";
    }

    @GetMapping("/users")
    public String manageUsers(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("users", userRepository.findAll());
        User userToEdit = null;
        if (editId != null) {
            userToEdit = userRepository.findById(editId).orElse(null);
        }
        if (userToEdit == null) {
            userToEdit = new User();
        }
        model.addAttribute("newUser", userToEdit);
        model.addAttribute("editMode", editId != null);
        model.addAttribute("activeTab", "users");
        return "admin/users";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user) {
        userRepository.save(user);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete/{id}")
    @Transactional
    public String deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            taskRepository.deleteByUser(user);
            userRepository.delete(user);
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/statuses")
    public String manageStatuses(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("statuses", taskStatusRepository.findAllByOrderByDisplayOrderAsc());
        TaskStatus statusToEdit = null;
        if (editId != null) {
            statusToEdit = taskStatusRepository.findById(editId).orElse(null);
        }
        if (statusToEdit == null) {
            statusToEdit = new TaskStatus();
        }
        model.addAttribute("newStatus", statusToEdit);
        model.addAttribute("editMode", editId != null);
        model.addAttribute("activeTab", "statuses");
        return "admin/statuses";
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
        return "redirect:/admin/statuses";
    }

    @PostMapping("/statuses/delete/{id}")
    public String deleteStatus(@PathVariable Long id) {
        taskStatusRepository.deleteById(id);
        return "redirect:/admin/statuses";
    }

    @GetMapping("/mail")
    public String manageMailConfig(Model model) {
        com.weemeet.model.MailConfig mailConfig = mailConfigRepository.findAll().stream().findFirst().orElseGet(() -> {
            com.weemeet.model.MailConfig c = new com.weemeet.model.MailConfig();
            return mailConfigRepository.save(c);
        });
        model.addAttribute("mailConfig", mailConfig);
        model.addAttribute("activeTab", "mail");
        return "admin/mail";
    }

    @PostMapping("/mail/save")
    public String saveMailConfig(@ModelAttribute com.weemeet.model.MailConfig mailConfig, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        if (mailConfig.getId() != null) {
            com.weemeet.model.MailConfig existing = mailConfigRepository.findById(mailConfig.getId()).orElse(null);
            if (existing != null) {
                if (mailConfig.getPassword() == null || mailConfig.getPassword().isEmpty()) {
                    mailConfig.setPassword(existing.getPassword());
                }
            }
        }
        mailConfigRepository.save(mailConfig);
        redirectAttributes.addFlashAttribute("successMessage", "SMTP Mail configuration saved successfully to database!");
        return "redirect:/admin/mail";
    }
}
