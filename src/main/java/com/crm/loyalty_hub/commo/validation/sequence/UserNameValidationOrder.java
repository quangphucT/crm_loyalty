package com.crm.loyalty_hub.commo.validation.sequence;

import com.crm.loyalty_hub.commo.validation.group.user.UserNamePatternGroup;
import com.crm.loyalty_hub.commo.validation.group.user.UsernameNotBlankGroup;
import jakarta.validation.GroupSequence;

@GroupSequence({UsernameNotBlankGroup.class, UserNamePatternGroup.class})
public interface UserNameValidationOrder {
}
