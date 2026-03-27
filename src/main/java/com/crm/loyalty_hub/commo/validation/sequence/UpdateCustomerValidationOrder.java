package com.crm.loyalty_hub.commo.validation.sequence;

import com.crm.loyalty_hub.commo.validation.group.address.ProvinceGroup;
import com.crm.loyalty_hub.commo.validation.group.user.FullNameNotBlankGroup;
import jakarta.validation.GroupSequence;

@GroupSequence({FullNameNotBlankGroup.class, PhoneValidationOrder.class,EmailValidationOrder.class, ProvinceGroup.class  })
public interface UpdateCustomerValidationOrder {
}
