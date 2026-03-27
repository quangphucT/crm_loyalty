package com.crm.loyalty_hub.commo.validation.sequence;
import com.crm.loyalty_hub.commo.validation.group.email.EmailNotBlankGroup;
import com.crm.loyalty_hub.commo.validation.group.email.EmailValidGroup;
import jakarta.validation.GroupSequence;

@GroupSequence({EmailNotBlankGroup.class, EmailValidGroup.class})
public interface EmailValidationOrder {
}
