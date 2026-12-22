package com.weemeet.controller;

import com.weemeet.model.Task;
import com.weemeet.model.TaskStatus;
import com.weemeet.model.User;
import com.weemeet.repository.TaskRepository;
import com.weemeet.repository.TaskStatusRepository;
import com.weemeet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskStatusRepository taskStatusRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String index(@RequestParam(required = false) Long picId,
                        @RequestParam(required = false) String status,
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

        model.addAttribute("tasks", tasks);
        model.addAttribute("users", users);
        model.addAttribute("selectedUser", selectedUser);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", taskStatusRepository.findAllByOrderByDisplayOrderAsc());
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
        if (taskStatus.getBadgeStyle() == null || taskStatus.getBadgeStyle().isEmpty()) {
            taskStatus.setBadgeStyle("bg-zinc-100 text-zinc-800");
        }
        if (taskStatus.getDisplayOrder() == null) {
            taskStatus.setDisplayOrder(10);
        }
        taskStatusRepository.save(taskStatus);
        return "redirect:/";
    }

    @PostMapping("/tasks/save")
    public String saveTask(@ModelAttribute Task task, @RequestParam Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Invalid user ID"));
        task.setUser(user);
        taskRepository.save(task);
        return "redirect:/?picId=" + userId;
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user) {
        userrepositorySave(user);
        return "redirect:/";
    }

    private void userrepositorySave(User user) {
        userRepository.save(user);
    }

    @PostMapping("/tasks/update-status")
    public String updateTaskStatus(@RequestParam Long taskId,
                                   @RequestParam String status,
                                   @RequestParam(required = false) String notes,
                                   @RequestParam(required = false) Long redirectPicId) {
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new IllegalArgumentException("Invalid task ID"));
        task.setStatus(status);
        if (notes != null) {
            task.setNotes(notes);
        }
        taskRepository.save(task);
        String redirect = "/";
        if (redirectPicId != null) {
            redirect += "?picId=" + redirectPicId;
        }
        return "redirect:" + redirect;
    }
}
