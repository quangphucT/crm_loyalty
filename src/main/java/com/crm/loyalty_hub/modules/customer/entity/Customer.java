package com.crm.loyalty_hub.modules.customer.entity;

import com.crm.loyalty_hub.modules.loyalty.entity.Point_History;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "customers", indexes = {
        @Index(name = "idx_customer_phone", columnList = "phone"),
        @Index(name = "idx_customer_name", columnList = "full_name"),
        @Index(name = "idx_customer_province", columnList = "province")
})
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Schema(defaultValue = "false")
    Boolean isDeleted = false;
    @Column(unique = true, nullable = false)
    private String customerCode;

    @NotBlank(message = "Tên đầy đủ không được để trống")
    private String fullName;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)(3[2-9]|5[689]|7[06-9]|8[1-9]|9[0-9])[0-9]{7}$", message = "Số điện thoại không hợp lệ")
    @Column(unique = true, nullable = false)
    private String phone;

    @NotBlank(message = "Tỉnh/Thành phố không được để trống")
    private String province;

    @NotNull(message = "Điểm không được để trống")
    @Min(value = 0, message = "Điểm tích lũy phải >= 0")
    private Integer totalPoints;

    private String referralCode;

    @OneToMany(mappedBy = "customer")
    @JsonIgnore
    private List<Point_History> pointHistories;
}
