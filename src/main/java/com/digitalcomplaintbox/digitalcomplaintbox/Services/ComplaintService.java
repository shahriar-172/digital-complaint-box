package com.digitalcomplaintbox.digitalcomplaintbox.Services;


import com.digitalcomplaintbox.digitalcomplaintbox.model.Complaint;
import com.digitalcomplaintbox.digitalcomplaintbox.model.User;
import com.digitalcomplaintbox.digitalcomplaintbox.repository.ComplaintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final String uploadDir = "uploads/complaints/";

    public Complaint createComplaint(Complaint complaint, User user, MultipartFile image) {
        complaint.setUser(user);

        if (image != null && !image.isEmpty()) {
            String imagePath = saveImage(image);
            complaint.setImagePath(imagePath);
        }

        return complaintRepository.save(complaint);
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Complaint> getComplaintsByUser(User user) {
        return complaintRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Complaint getComplaintById(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found with id: " + id));
    }

    public Complaint updateComplaintStatus(Long id, String status, String adminResponse) {
        Complaint complaint = getComplaintById(id);

        // Convert string to enum
        switch (status.toUpperCase()) {
            case "PENDING":
                complaint.setStatus(Complaint.ComplaintStatus.PENDING);
                break;
            case "IN_PROGRESS":
                complaint.setStatus(Complaint.ComplaintStatus.IN_PROGRESS);
                break;
            case "RESOLVED":
                complaint.setStatus(Complaint.ComplaintStatus.RESOLVED);
                break;
            case "REJECTED":
                complaint.setStatus(Complaint.ComplaintStatus.REJECTED);
                break;
            default:
                throw new RuntimeException("Invalid status: " + status);
        }

        if (adminResponse != null && !adminResponse.isEmpty()) {
            complaint.setAdminResponse(adminResponse);
        }

        return complaintRepository.save(complaint);
    }

    public Complaint updateComplaintPriority(Long id, String priority) {
        Complaint complaint = getComplaintById(id);

        // Convert string to enum
        switch (priority.toUpperCase()) {
            case "LOW":
                complaint.setPriority(Complaint.Priority.LOW);
                break;
            case "MEDIUM":
                complaint.setPriority(Complaint.Priority.MEDIUM);
                break;
            case "HIGH":
                complaint.setPriority(Complaint.Priority.HIGH);
                break;
            case "URGENT":
                complaint.setPriority(Complaint.Priority.URGENT);
                break;
            default:
                throw new RuntimeException("Invalid priority: " + priority);
        }

        return complaintRepository.save(complaint);
    }

    public void deleteComplaint(Long id) {
        Complaint complaint = getComplaintById(id);

        // Delete image file if exists
        if (complaint.getImagePath() != null) {
            try {
                Path imagePath = Paths.get(complaint.getImagePath());
                Files.deleteIfExists(imagePath);
            } catch (IOException e) {
                // Log error but don't fail the deletion
                System.err.println("Error deleting image: " + e.getMessage());
            }
        }

        complaintRepository.deleteById(id);
    }

    public List<Complaint> getPendingComplaintsByPriority() {
        return complaintRepository.findPendingComplaintsByPriority();
    }

    public Long getComplaintCountByStatus(String status) {
        return complaintRepository.countByStatus(status);
    }

    private String saveImage(MultipartFile image) {
        try {
            // Create upload directory if not exists
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = image.getOriginalFilename();
            String extension = originalFilename != null ?
                    originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;

            Path filePath = uploadPath.resolve(filename);
            Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return uploadDir + filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image: " + e.getMessage());
        }
    }
}