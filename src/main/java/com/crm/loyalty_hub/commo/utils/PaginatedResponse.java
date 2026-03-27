package com.crm.loyalty_hub.commo.utils;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PaginatedResponse<T> {
    private String message;
    private List<T> data;
    private int currentPage;
    private long totalItems;
    private int totalPages;

}
