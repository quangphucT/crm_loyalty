package com.crm.loyalty_hub.modules.loyalty.service;

import com.crm.loyalty_hub.commo.exception.NotFoundException;
import com.crm.loyalty_hub.modules.auth.entity.User;
import com.crm.loyalty_hub.modules.auth.service.AuthenticationService;
import com.crm.loyalty_hub.modules.customer.entity.Customer;
import com.crm.loyalty_hub.modules.customer.repository.CustomerRepository;
import com.crm.loyalty_hub.modules.loyalty.dto.EarnRedeemScoreRequest;
import com.crm.loyalty_hub.modules.loyalty.entity.Point_History;
import com.crm.loyalty_hub.modules.loyalty.repository.LoyaltyRepository;
import jakarta.transaction.Transactional;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoyaltyService {
    @Autowired
    LoyaltyRepository loyaltyRepository;
    @Autowired
    CustomerRepository customerRepository;
    @Autowired
    AuthenticationService authenticationService;
    @Transactional

    public void earnScore(Integer id, EarnRedeemScoreRequest earnScoreRequest) throws BadRequestException {
        Customer customer = customerRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Khách hàng không tồn tại"));
        if (earnScoreRequest.getPoints() <= 0) {
            throw new BadRequestException("Điểm phải lớn hơn 0");
        }
        int newTotalPoints = customer.getTotalPoints() + earnScoreRequest.getPoints();
        customer.setTotalPoints(newTotalPoints);
        Point_History point_history = new Point_History();
        point_history.setChangeAmount(earnScoreRequest.getPoints());
        point_history.setReason(earnScoreRequest.getReason());
        point_history.setCreatedAt(LocalDateTime.now());
        point_history.setCustomer(customer);
        User user = authenticationService.getCurrentAccount();
        point_history.setUser(user);
        loyaltyRepository.save(point_history);
        customerRepository.save(customer);
    }
    @Transactional
    public void redeemScore(Integer id, EarnRedeemScoreRequest redeemScoreRequest) throws BadRequestException {

        Customer customer = customerRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Khách hàng không tồn tại"));

        if(redeemScoreRequest.getPoints() <= 0){
            throw new BadRequestException("Điểm phải lớn hơn 0");
        }
        if (customer.getTotalPoints() < redeemScoreRequest.getPoints()) {
            throw new BadRequestException("Không thể trừ điểm: số dư hiện tại là " + customer.getTotalPoints() + " điểm");
        }

        int newBalance = customer.getTotalPoints() - redeemScoreRequest.getPoints();
        customer.setTotalPoints(newBalance);

        Point_History history = new Point_History();
        history.setCustomer(customer);
        history.setChangeAmount(-redeemScoreRequest.getPoints());
        history.setReason(redeemScoreRequest.getReason());
        history.setCreatedAt(LocalDateTime.now());
        history.setUser(authenticationService.getCurrentAccount());
        loyaltyRepository.save(history);
        customerRepository.save(customer);
    }
    public Page<Point_History> getListPointHistory(Pageable pageable, Integer customerId) throws BadRequestException {
        Customer customer = customerRepository.findByIdAndIsDeletedFalse(customerId)
                .orElseThrow(() -> new NotFoundException("Khách hàng không tồn tại"));
        return loyaltyRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId(), pageable);
    }
}
