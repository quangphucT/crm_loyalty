package com.crm.loyalty_hub.commo.validation.sequence;

import com.crm.loyalty_hub.commo.validation.group.phone.PhoneNotBlankGroup;
import com.crm.loyalty_hub.commo.validation.group.phone.PhonePatternGroup;
import jakarta.validation.GroupSequence;

@GroupSequence({PhoneNotBlankGroup.class, PhonePatternGroup.class})
public interface PhoneValidationOrder {
}
