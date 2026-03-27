package com.crm.loyalty_hub.modules.loyalty.dto;
import com.crm.loyalty_hub.commo.validation.group.points.MinGroup;
import com.crm.loyalty_hub.commo.validation.group.points.NotNullGroup;
import com.crm.loyalty_hub.commo.validation.group.reason.ReasonGroup;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EarnRedeemScoreRequest {
    @NotNull(message = "Điểm không được null", groups = NotNullGroup.class)
    @Min(value = 0, message = "Điểm phải >= 0", groups = MinGroup.class)
    private Integer points;
    @NotBlank(message = "Lý do không được để trống", groups = ReasonGroup.class)
    private String reason;
}
