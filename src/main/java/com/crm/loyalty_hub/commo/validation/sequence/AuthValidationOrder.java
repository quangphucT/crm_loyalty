package com.crm.loyalty_hub.commo.validation.sequence;

import com.crm.loyalty_hub.commo.validation.group.role.RoleGroup;
import jakarta.validation.GroupSequence;

@GroupSequence({UserNameValidationOrder.class, PasswordValidationOrder.class, RoleGroup.class})
public interface AuthValidationOrder {
}