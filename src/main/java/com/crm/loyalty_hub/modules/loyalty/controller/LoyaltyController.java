package com.crm.loyalty_hub.modules.loyalty.controller;

import com.crm.loyalty_hub.commo.utils.PaginatedResponse;
import com.crm.loyalty_hub.commo.validation.sequence.EarnRedeemScoreValidationOrder;
import com.crm.loyalty_hub.modules.customer.dto.ActiveCustomersResponse;
import com.crm.loyalty_hub.modules.loyalty.dto.EarnRedeemScoreRequest;
import com.crm.loyalty_hub.modules.loyalty.entity.Point_History;
import com.crm.loyalty_hub.modules.loyalty.service.LoyaltyService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/customers/")
@SecurityRequirement(name = "api")
public class LoyaltyController {
    @Autowired
    LoyaltyService loyaltyService;
    @PostMapping("{id}/points/earn")
    public ResponseEntity earnScore(@PathVariable Integer id, @Validated(EarnRedeemScoreValidationOrder.class) @RequestBody EarnRedeemScoreRequest earnScoreRequest) throws BadRequestException {
        loyaltyService.earnScore(id, earnScoreRequest);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "Cộng điểm thành công");
        return ResponseEntity.ok(response);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("{id}/points/redeem")
    public ResponseEntity redeemPoints(@PathVariable Integer id, @Validated(EarnRedeemScoreValidationOrder.class) @RequestBody EarnRedeemScoreRequest redeemRequest) throws BadRequestException {
        loyaltyService.redeemScore(id, redeemRequest );
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "Trừ điểm thành công");
        return ResponseEntity.ok(response);
    }
    @GetMapping("{customerId}/points/history")
    public ResponseEntity getPointsHistory(@PathVariable Integer customerId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) throws BadRequestException {
        Pageable pageable = PageRequest.of(page, size);
        Page<Point_History> response = loyaltyService.getListPointHistory(pageable,customerId);
        PaginatedResponse<Point_History> res = new PaginatedResponse<>(
                "Tìm kiếm khách hàng thành công",
                response.getContent(),
                response.getNumber(),
                response.getTotalElements(),
                response.getTotalPages()
        );
        return ResponseEntity.ok(res);
    }
}
