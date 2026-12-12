package com.example.lms.controller;

import com.example.lms.dto.RoleUpdateRequest;
import com.example.lms.dto.StatsResponse;
import com.example.lms.dto.UserResponse;
import com.example.lms.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<UserResponse> getUsers() {
        return adminService.getUsers();
    }

    @PatchMapping("/users/{userId}/role")
    public UserResponse updateRole(@PathVariable Long userId,
                                   @Valid @RequestBody RoleUpdateRequest request) {
        return adminService.updateRole(userId, request);
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public StatsResponse getStats() {
        return adminService.getStats();
    }
}