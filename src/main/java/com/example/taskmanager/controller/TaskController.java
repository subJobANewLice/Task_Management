package com.example.taskmanager.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;

@Controller
public class TaskController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskController(TaskRepository taskRepository,
            UserRepository userRepository) {
    		this.taskRepository = taskRepository;
    		this.userRepository = userRepository; 
    }

    @GetMapping("/tasks")
    public String listTasks(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName()).orElseThrow(() -> new RuntimeException("User not found"));
    	
    	List<Task> tasks = taskRepository.findByUser(user);

        model.addAttribute("tasks", tasks);
        return "task-list"; // Thymeleaf テンプレート名
    }
    
    @GetMapping("/tasks/new")
    public String showCreateForm(Model model) {
	model.addAttribute("task", new Task());
	return "task-form"; // 新規作成用のテンプレート
    }

    @PostMapping("/tasks")
    public String createTask(@ModelAttribute Task task) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));

        task.setUser(user);

        taskRepository.save(task);

        return "redirect:/tasks";
    }
 
    @GetMapping("/tasks/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid task Id:" + id));

        model.addAttribute("task", task);
        return "task-edit"; // 編集用テンプレート
    }

    @PostMapping("/tasks/{id}/update")
    public String updateTask(@PathVariable Long id, @ModelAttribute Task updatedTask) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid task Id:" + id));

        task.setTitle(updatedTask.getTitle());
        task.setDescription(updatedTask.getDescription());
        task.setDueDate(updatedTask.getDueDate());
        task.setStatus(updatedTask.getStatus());

        taskRepository.save(task);

        return "redirect:/tasks";
    }
    
    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id) {

        taskRepository.deleteById(id);

        return "redirect:/tasks";
    }
}
