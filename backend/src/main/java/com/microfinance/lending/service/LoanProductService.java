package com.microfinance.lending.service;

import com.microfinance.lending.dto.CreateLoanProductRequest;
import com.microfinance.lending.dto.LoanProductResponse;
import com.microfinance.lending.dto.UpdateLoanProductRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LoanProductService {

    LoanProductResponse createProduct(CreateLoanProductRequest request);

    LoanProductResponse updateProduct(UUID productId, UpdateLoanProductRequest request);

    LoanProductResponse activateProduct(UUID productId);

    LoanProductResponse deactivateProduct(UUID productId);

    LoanProductResponse getProduct(UUID productId);

    Page<LoanProductResponse> listProducts(Boolean isActive, String productCode, String productName, Pageable pageable);
}
