package com.crm.loyalty_hub.modules.auth.repository;

import com.crm.loyalty_hub.modules.auth.entity.User;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface AuthenticationRepository extends CrudRepository<User, UUID> {
   User findUserById(UUID id);
   boolean existsByUsername(String username);
   User findUserByUsername(String username);
}
