package com.crm.loyalty_hub.commo.validation.sequence;

import com.crm.loyalty_hub.commo.validation.group.reason.ReasonGroup;
import jakarta.validation.GroupSequence;

@GroupSequence({PointsValidationOrder.class, ReasonGroup.class})
public interface EarnRedeemScoreValidationOrder {
}
