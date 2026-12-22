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

    @GetMapping
    public String adminRoot() {
        return "redirect:/admin/users";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("newUser", new User());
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
    public String manageStatuses(Model model) {
        model.addAttribute("statuses", taskStatusRepository.findAllByOrderByDisplayOrderAsc());
        model.addAttribute("newStatus", new TaskStatus());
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
        if (taskStatus.getBadgeStyle() == null || taskStatus.getBadgeStyle().isEmpty()) {
            taskStatus.setBadgeStyle("bg-zinc-100 text-zinc-800");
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
}
