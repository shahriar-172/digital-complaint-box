package com.digitalcomplaintbox.digitalcomplaintbox.repository;
import com.digitalcomplaintbox.digitalcomplaintbox.model.Complaint;

import com.digitalcomplaintbox.digitalcomplaintbox.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByUser(User user);
    List<Complaint> findByUserOrderByCreatedAtDesc(User user);
    List<Complaint> findAllByOrderByCreatedAtDesc();

    @Query("SELECT c FROM Complaint c WHERE c.status = 'PENDING' ORDER BY c.priority DESC, c.createdAt ASC")
    List<Complaint> findPendingComplaintsByPriority();

    Long countByStatus(String status);
}
