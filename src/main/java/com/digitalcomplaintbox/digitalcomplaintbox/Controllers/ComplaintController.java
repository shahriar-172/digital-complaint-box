package com.digitalcomplaintbox.digitalcomplaintbox.Controllers;



import com.digitalcomplaintbox.digitalcomplaintbox.model.Complaint;
import com.digitalcomplaintbox.digitalcomplaintbox.model.User;
import com.digitalcomplaintbox.digitalcomplaintbox.Services.ComplaintService;
import com.digitalcomplaintbox.digitalcomplaintbox.Services.UserService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.digitalcomplaintbox.digitalcomplaintbox.dto.ApiResponse;
import com.digitalcomplaintbox.digitalcomplaintbox.dto.ComplaintRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<ApiResponse<Complaint>> createComplaint(
            @Valid @ModelAttribute ComplaintRequest request,
            @RequestParam(required = false) MultipartFile image,
            Authentication authentication
    ) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Complaint complaint = new Complaint();
            complaint.setTitle(request.getTitle());
            complaint.setDescription(request.getDescription());
            complaint.setCategory(Complaint.ComplaintCategory.valueOf(request.getCategory()));
            complaint.setLocation(request.getLocation());
            complaint.setArea(request.getArea());
            complaint.setWard(request.getWard());

            if (request.getPriority() != null && !request.getPriority().isEmpty()) {
                complaint.setPriority(Complaint.Priority.valueOf(request.getPriority()));
            }

            Complaint savedComplaint = complaintService.createComplaint(complaint, user, image);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Complaint created successfully", savedComplaint));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Complaint>>> getAllComplaints() {
        try {
            List<Complaint> complaints = complaintService.getAllComplaints();
            return ResponseEntity.ok(ApiResponse.success("Complaints retrieved successfully", complaints));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/my-complaints")
    public ResponseEntity<ApiResponse<List<Complaint>>> getMyComplaints(Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<Complaint> complaints = complaintService.getComplaintsByUser(user);
            return ResponseEntity.ok(ApiResponse.success("Your complaints retrieved successfully", complaints));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Complaint>> getComplaintById(@PathVariable Long id) {
        try {
            Complaint complaint = complaintService.getComplaintById(id);
            return ResponseEntity.ok(ApiResponse.success("Complaint retrieved successfully", complaint));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComplaint(
            @PathVariable Long id,
            Authentication authentication
    ) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Complaint complaint = complaintService.getComplaintById(id);

            // Only allow user to delete their own complaint or admin
            if (!complaint.getUser().getId().equals(user.getId()) &&
                    !user.getRole().name().equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("You don't have permission to delete this complaint"));
            }

            complaintService.deleteComplaint(id);
            return ResponseEntity.ok(ApiResponse.success("Complaint deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
