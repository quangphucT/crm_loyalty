package com.crm.loyalty_hub.modules.customer.repository;
import com.crm.loyalty_hub.modules.customer.entity.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    Customer findTopByOrderByIdDesc();
    @Query("SELECT c FROM Customer c " +
            "WHERE (:phone IS NULL OR c.phone LIKE CONCAT(:phone, '%')) " +
            "AND (:name IS NULL OR c.fullName LIKE CONCAT(:name, '%')) " +
            "AND (:province IS NULL OR c.province = :province)" +
            "AND c.isDeleted = false"
    )
    Page<Customer> searchCustomers(@Param("phone") String phone, @Param("name") String name, @Param("province") String province, Pageable pageable);
    Optional<Customer> findByIdAndIsDeletedFalse(Integer id);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    boolean existsByPhoneAndIdNot(String phone, Integer id);
    boolean existsByEmailAndIdNot(String email, Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Customer c WHERE c.id = :id AND c.isDeleted = false")
    Optional<Customer> findByIdForUpdate(@Param("id") Integer id);

}
