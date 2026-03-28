package com.crm.loyalty_hub.modules.customer.service;

import com.crm.loyalty_hub.commo.exception.DuplicationException;
import com.crm.loyalty_hub.commo.exception.NotFoundException;
import com.crm.loyalty_hub.modules.customer.dto.ActiveCustomersResponse;
import com.crm.loyalty_hub.modules.customer.dto.CreateCustomerRequest;
import com.crm.loyalty_hub.modules.customer.dto.CreateCustomerResponse;

import com.crm.loyalty_hub.modules.customer.dto.UpdateCustomerRequest;
import com.crm.loyalty_hub.modules.customer.entity.Customer;
import com.crm.loyalty_hub.modules.customer.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    @Autowired
    CustomerRepository customerRepository;

    @Transactional
    public CreateCustomerResponse createCustomer(CreateCustomerRequest createCustomerRequest) {
        if (customerRepository.existsByEmail(createCustomerRequest.getEmail())) {
            throw new DuplicationException("Email đã tồn tại");
        }
        if (customerRepository.existsByPhone(createCustomerRequest.getPhone())) {
            throw new DuplicationException("Số điện thoại đã tồn tại");
        }
        Customer customer = new Customer();
        String code = generateCustomerCode();
        customer.setCustomerCode(code);
        customer.setFullName(createCustomerRequest.getFullName());
        customer.setEmail(createCustomerRequest.getEmail());
        customer.setPhone(createCustomerRequest.getPhone());
        customer.setProvince(createCustomerRequest.getProvince());
        customer.setTotalPoints(0);
        if(createCustomerRequest.getReferralCode() != null  && !createCustomerRequest.getReferralCode().isBlank()) {
            customer.setReferralCode(createCustomerRequest.getReferralCode());
        }else{
            customer.setReferralCode(null);
        }
       Customer savedCustomer = customerRepository.save(customer);
        CreateCustomerResponse createCustomerResponse = new CreateCustomerResponse();
        createCustomerResponse.setCustomerCode(savedCustomer.getCustomerCode());
        createCustomerResponse.setFullName(savedCustomer.getFullName());
        createCustomerResponse.setEmail(savedCustomer.getEmail());
        createCustomerResponse.setPhone(savedCustomer.getPhone());
        createCustomerResponse.setProvince(savedCustomer.getProvince());
        createCustomerResponse.setTotalPoints(savedCustomer.getTotalPoints());
        createCustomerResponse.setReferralCode(savedCustomer.getReferralCode());
        return createCustomerResponse;
    }
    public void updateCustomer(Integer id, UpdateCustomerRequest updateCustomerRequest) {

        Customer customer = customerRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Khách hàng không tồn tại"));
        //  CHỈ check nếu email thay đổi (tối ưu hơn)
        if (!customer.getEmail().equals(updateCustomerRequest.getEmail())) {
            if (customerRepository.existsByEmailAndIdNot(
                    updateCustomerRequest.getEmail(), id)) {
                throw new DuplicationException("Email đã tồn tại");
            }
        }
        //  CHỈ check nếu phone thay đổi
        if (!customer.getPhone().equals(updateCustomerRequest.getPhone())) {
            if (customerRepository.existsByPhoneAndIdNot(
                    updateCustomerRequest.getPhone(), id)) {
                throw new DuplicationException("Số điện thoại đã tồn tại");
            }
        }

        customer.setFullName(updateCustomerRequest.getFullName());
        customer.setEmail(updateCustomerRequest.getEmail());
        customer.setPhone(updateCustomerRequest.getPhone());
        customer.setProvince(updateCustomerRequest.getProvince());

        if (updateCustomerRequest.getReferralCode() != null) {
            customer.setReferralCode(updateCustomerRequest.getReferralCode());
        } else {
            customer.setReferralCode(null);
        }

        customerRepository.save(customer);
    }
    public void deleteCustomer(Integer id) {
        Customer customer = customerRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Khách hàng không tồn tại"));
        customer.setIsDeleted(true);
        customerRepository.save(customer);
    }
    public Page<ActiveCustomersResponse> seachingCustomers(Pageable pageable, String phone, String fullName, String province) {
        Page<Customer> customers = customerRepository.searchCustomers(
                phone != null && !phone.isEmpty() ? phone : null,
                fullName != null && !fullName.isEmpty() ? fullName : null,
                province != null && !province.isEmpty() ? province : null,
                pageable);
        return customers.map(c -> new ActiveCustomersResponse(
                c.getId(),
                c.getCustomerCode(),
                c.getFullName(),
                c.getEmail(),
                c.getPhone(),
                c.getProvince(),
                c.getTotalPoints(),
                c.getReferralCode()
        ));
    }
    private String generateCustomerCode() {
        Customer last = customerRepository.findTopByOrderByIdDesc();
        int next = 1;
        if (last != null) {
            String lastCode = last.getCustomerCode(); // KH001
            int num = Integer.parseInt(lastCode.substring(2));
            next = num + 1;
        }
        return String.format("KH%03d", next);
    }
}
