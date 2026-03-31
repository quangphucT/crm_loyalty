package com.crm.loyalty_hub.modules.customer.controller;

import com.crm.loyalty_hub.commo.utils.PaginatedResponse;
import com.crm.loyalty_hub.commo.validation.sequence.CreateCustomerValidationOrder;
import com.crm.loyalty_hub.commo.validation.sequence.UpdateCustomerValidationOrder;
import com.crm.loyalty_hub.modules.customer.dto.ActiveCustomersResponse;
import com.crm.loyalty_hub.modules.customer.dto.CreateCustomerRequest;
import com.crm.loyalty_hub.modules.customer.dto.CreateCustomerResponse;

import com.crm.loyalty_hub.modules.customer.dto.UpdateCustomerRequest;
import com.crm.loyalty_hub.modules.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/")
@SecurityRequirement(name = "api")
public class CustomerAPI {
    @Autowired
    CustomerService customerService;
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("customers")
    public ResponseEntity createCustomer(@Validated(CreateCustomerValidationOrder.class) @RequestBody CreateCustomerRequest createCustomerRequest) {
        CreateCustomerResponse createCustomerResponse = customerService.createCustomer(createCustomerRequest);
        Map<String,Object> response = new LinkedHashMap<>();
        response.put("message", "Tạo khách hàng thành công");
        response.put("data", createCustomerResponse);
        return ResponseEntity.ok(response);
    }
    @GetMapping("customers")
    public ResponseEntity getCustomersActive(@RequestParam(required = false) String phone, @RequestParam(required = false) String fullName, @RequestParam(required = false) String province,  @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size){
        Pageable pageable = PageRequest.of(page, size);
           Page<ActiveCustomersResponse> customers = customerService.seachingCustomers(pageable,phone,fullName,province);
           PaginatedResponse<ActiveCustomersResponse> response = new PaginatedResponse<>(
                   "Tìm kiếm khách hàng thành công",
                   customers.getContent(),
                   customers.getNumber(),
                   customers.getTotalElements(),
                   customers.getTotalPages()
           );
        return ResponseEntity.ok(response);

    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("customers/{id}")
    public ResponseEntity updateCustomer(@PathVariable Integer id, @Validated(UpdateCustomerValidationOrder.class) @RequestBody UpdateCustomerRequest updateCustomerRequest){
            customerService.updateCustomer(id, updateCustomerRequest);
            Map<String,Object> response = new LinkedHashMap<>();
            response.put("message", "Cập nhật thông tin khách hàng thành công");
            return  ResponseEntity.ok(response);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("customers/{id}")
    public ResponseEntity deleteCustomer(@PathVariable Integer id){
          customerService.deleteCustomer(id);
          Map<String,Object> response = new LinkedHashMap<>();
          response.put("message", "Xoá khách hàng thành công");
          return  ResponseEntity.ok(response);
    }
}
