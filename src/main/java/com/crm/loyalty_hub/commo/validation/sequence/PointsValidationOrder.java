package com.crm.loyalty_hub.commo.validation.sequence;

import com.crm.loyalty_hub.commo.validation.group.points.MinGroup;
import com.crm.loyalty_hub.commo.validation.group.points.NotNullGroup;
import jakarta.validation.GroupSequence;

@GroupSequence({NotNullGroup.class, MinGroup.class})
public interface PointsValidationOrder {
}
