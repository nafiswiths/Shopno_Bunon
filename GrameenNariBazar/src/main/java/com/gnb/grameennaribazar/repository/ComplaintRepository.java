package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.Complaint;
import com.gnb.grameennaribazar.model.Order;
import com.gnb.grameennaribazar.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Integer> {

    List<Complaint> findByBuyerOrderByCreatedAtDesc(User buyer);

    List<Complaint> findByBuyer_UserIdOrderByCreatedAtDesc(Integer buyerId);

    List<Complaint> findByOrder(Order order);

    List<Complaint> findByStatusOrderByCreatedAtDesc(
            Complaint.ComplaintStatus status
    );

    List<Complaint> findByIssueType(Complaint.IssueType issueType);
}