package com.crm.loyalty_hub.modules.customer.dto;

import lombok.Data;

@Data
public class CreateCustomerResponse {
    private String customerCode;
    private String fullName;
    private String email;
    private String phone;
    private String province;
    private Integer totalPoints = 0;
    private String referralCode;
}
