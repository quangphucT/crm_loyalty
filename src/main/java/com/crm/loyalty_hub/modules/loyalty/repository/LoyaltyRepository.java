package com.crm.loyalty_hub.modules.loyalty.repository;

import com.crm.loyalty_hub.modules.loyalty.entity.Point_History;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoyaltyRepository extends JpaRepository<Point_History, Integer> {
    Page<Point_History> findByCustomerIdOrderByCreatedAtDesc(Integer customerId, Pageable pageable);
}
