package com.crm.loyalty_hub.modules.customer.dto;

import com.crm.loyalty_hub.commo.validation.group.address.ProvinceGroup;
import com.crm.loyalty_hub.commo.validation.group.email.EmailNotBlankGroup;
import com.crm.loyalty_hub.commo.validation.group.email.EmailValidGroup;
import com.crm.loyalty_hub.commo.validation.group.phone.PhoneNotBlankGroup;
import com.crm.loyalty_hub.commo.validation.group.phone.PhonePatternGroup;
import com.crm.loyalty_hub.commo.validation.group.user.FullNameNotBlankGroup;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCustomerRequest {
    @NotBlank(message = "Tên đầy đủ không được để trống", groups = FullNameNotBlankGroup.class)
    private String fullName;
    @NotBlank(message = "Số điện thoại không được để trống", groups = PhoneNotBlankGroup.class)
    @Pattern(regexp = "^(0|\\+84)(3[2-9]|5[689]|7[06-9]|8[1-9]|9[0-9])[0-9]{7}$", message = "Số điện thoại không hợp lệ", groups = PhonePatternGroup.class)
    @Column(unique = true, nullable = false)
    private String phone;
    @NotBlank(message = "Email không được để trống", groups = EmailNotBlankGroup.class)
    @Email(message = "Email không hợp lệ", groups =  EmailValidGroup.class)
    @Column(unique = true, nullable = false)
    private String email;
    @NotBlank(message = "Tỉnh/Thành phố không được để trống", groups = ProvinceGroup.class)
    private String province;
    private String referralCode;
}
