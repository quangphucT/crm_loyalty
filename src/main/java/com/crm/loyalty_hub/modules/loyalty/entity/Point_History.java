package com.crm.loyalty_hub.modules.loyalty.entity;

import com.crm.loyalty_hub.modules.auth.entity.User;
import com.crm.loyalty_hub.modules.customer.entity.Customer;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Point_History {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer changeAmount;
    private String reason;
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)

    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)

    private User user;
}
