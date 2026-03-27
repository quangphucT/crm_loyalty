package com.crm.loyalty_hub.commo.validation.sequence;

import com.crm.loyalty_hub.commo.validation.group.auth.PasswordNotBlankGroup;
import com.crm.loyalty_hub.commo.validation.group.auth.PasswordPatternGroup;
import jakarta.validation.GroupSequence;

@GroupSequence({PasswordNotBlankGroup.class, PasswordPatternGroup.class})
public interface PasswordValidationOrder {
}
