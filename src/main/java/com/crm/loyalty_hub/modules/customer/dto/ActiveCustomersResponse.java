package com.crm.loyalty_hub.modules.customer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActiveCustomersResponse {
    private Integer id;
    private String customerCode;
    private String fullName;
    private String email;
    private String phone;
    private String province;
    private Integer totalPoints;
    private String referralCode;
}
