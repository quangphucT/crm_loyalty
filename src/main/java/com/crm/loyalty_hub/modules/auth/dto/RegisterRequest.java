package com.crm.loyalty_hub.modules.auth.dto;
import com.crm.loyalty_hub.commo.validation.group.auth.PasswordNotBlankGroup;
import com.crm.loyalty_hub.commo.validation.group.auth.PasswordPatternGroup;
import com.crm.loyalty_hub.commo.validation.group.role.RoleGroup;
import com.crm.loyalty_hub.commo.validation.group.user.UserNamePatternGroup;
import com.crm.loyalty_hub.commo.validation.group.user.UsernameNotBlankGroup;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Tên đăng nhập không được để trống", groups = UsernameNotBlankGroup.class)
    @Pattern(regexp = "^[a-zA-Z0-9._]{3,30}$", message = "Tên đăng nhập không có khoản trắng, không ký tự đặc biệt", groups = UserNamePatternGroup.class)
    @Column(nullable = false, unique = true)
    private String username;
    @NotBlank(message = "Mật khẩu không được để trống",groups = PasswordNotBlankGroup.class)
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).{6,}$",
            message = "Mật khẩu phải có ít nhất 6 ký tự, bao gồm ít nhất 1 chữ hoa, 1 số và 1 ký tự đặc biệt",groups = PasswordPatternGroup.class
    )
    private String password;
    @NotBlank(message = "Role không được để trống", groups = RoleGroup.class)
    private String role;
}
