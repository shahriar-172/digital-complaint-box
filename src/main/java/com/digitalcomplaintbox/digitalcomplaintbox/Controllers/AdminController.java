package com.digitalcomplaintbox.digitalcomplaintbox.Controllers;


import com.digitalcomplaintbox.digitalcomplaintbox.model.Complaint;
import com.digitalcomplaintbox.digitalcomplaintbox.Services.ComplaintService;
import org.springframework.web.bind.annotation.*;
import com.digitalcomplaintbox.digitalcomplaintbox.dto.ApiResponse;
import com.digitalcomplaintbox.digitalcomplaintbox.model.User;
import com.digitalcomplaintbox.digitalcomplaintbox.Services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ComplaintService complaintService;
    private final UserService userService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalComplaints", complaintService.getAllComplaints().size());
            stats.put("pendingComplaints", complaintService.getComplaintCountByStatus("PENDING"));
            stats.put("inProgressComplaints", complaintService.getComplaintCountByStatus("IN_PROGRESS"));
            stats.put("resolvedComplaints", complaintService.getComplaintCountByStatus("RESOLVED"));
            stats.put("totalUsers", userService.getAllUsers().size());

            return ResponseEntity.ok(ApiResponse.success("Dashboard stats retrieved", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<List<Complaint>>> getAllComplaints() {
        try {
            List<Complaint> complaints = complaintService.getAllComplaints();
            return ResponseEntity.ok(ApiResponse.success("All complaints retrieved", complaints));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/complaints/pending")
    public ResponseEntity<ApiResponse<List<Complaint>>> getPendingComplaints() {
        try {
            List<Complaint> complaints = complaintService.getPendingComplaintsByPriority();
            return ResponseEntity.ok(ApiResponse.success("Pending complaints retrieved", complaints));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/complaints/{id}/status")
    public ResponseEntity<ApiResponse<Complaint>> updateComplaintStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String adminResponse
    ) {
        try {
            Complaint complaint = complaintService.updateComplaintStatus(id, status, adminResponse);
            return ResponseEntity.ok(ApiResponse.success("Complaint status updated", complaint));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/complaints/{id}/priority")
    public ResponseEntity<ApiResponse<Complaint>> updateComplaintPriority(
            @PathVariable Long id,
            @RequestParam String priority
    ) {
        try {
            Complaint complaint = complaintService.updateComplaintPriority(id, priority);
            return ResponseEntity.ok(ApiResponse.success("Complaint priority updated", complaint));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/complaints/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComplaint(@PathVariable Long id) {
        try {
            complaintService.deleteComplaint(id);
            return ResponseEntity.ok(ApiResponse.success("Complaint deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(ApiResponse.success("All users retrieved", users));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
