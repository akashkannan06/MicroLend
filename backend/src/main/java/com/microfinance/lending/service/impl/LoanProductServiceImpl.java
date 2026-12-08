package com.microfinance.lending.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.CreateLoanProductRequest;
import com.microfinance.lending.dto.LoanProductResponse;
import com.microfinance.lending.dto.UpdateLoanProductRequest;
import com.microfinance.lending.entity.LoanProduct;
import com.microfinance.lending.exception.DuplicateResourceException;
import com.microfinance.lending.exception.InvalidProductConfigurationException;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.LoanProductRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.LoanProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class LoanProductServiceImpl implements LoanProductService {

    private final LoanProductRepository loanProductRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public LoanProductServiceImpl(LoanProductRepository loanProductRepository, AuditService auditService, ObjectMapper objectMapper) {
        this.loanProductRepository = loanProductRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public LoanProductResponse createProduct(CreateLoanProductRequest request) {
        validateAmountRange(request.getMinAmount().doubleValue(), request.getMaxAmount().doubleValue());
        
        loanProductRepository.findActiveByProductCode(request.getProductCode())
                .ifPresent(p -> {
                    throw new DuplicateResourceException("An active loan product with code " + request.getProductCode() + " already exists");
                });

        int nextVersion = loanProductRepository.findLatestByProductCode(request.getProductCode())
                .map(p -> p.getVersion() + 1)
                .orElse(1);

        LoanProduct product = new LoanProduct();
        product.setProductCode(request.getProductCode());
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setMinAmount(request.getMinAmount());
        product.setMaxAmount(request.getMaxAmount());
        product.setInterestRate(request.getInterestRate());
        product.setInterestMethod(request.getInterestMethod());
        product.setTenureMonthsOptions(request.getTenureMonthsOptions());
        product.setRepaymentFrequency(request.getRepaymentFrequency());
        product.setProcessingFeePct(request.getProcessingFeePct());
        product.setInsurancePremiumPct(request.getInsurancePremiumPct());
        product.setCycleNumber(request.getCycleNumber());
        product.setMinCibilScore(request.getMinCibilScore());
        product.setMinMembershipMonths(request.getMinMembershipMonths());
        product.setMaxDpd(request.getMaxDpd());
        product.setVersion(nextVersion);
        product.setIsActive(true);

        product = loanProductRepository.save(product);

        auditService.logAction("LoanProduct", product.getProductId().toString(), "CREATE", null, toJson(product));

        return mapToResponse(product);
    }

    @Override
    @Transactional
    public LoanProductResponse updateProduct(UUID productId, UpdateLoanProductRequest request) {
        validateAmountRange(request.getMinAmount().doubleValue(), request.getMaxAmount().doubleValue());

        LoanProduct existingProduct = loanProductRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found"));

        if (!existingProduct.getIsActive()) {
            throw new InvalidProductConfigurationException("Cannot update an inactive loan product. Please activate it first or create a new product.");
        }

        // We create a new version of the product to preserve historical links
        existingProduct.setIsActive(false);
        loanProductRepository.save(existingProduct);
        
        String oldJson = toJson(existingProduct);

        LoanProduct newProduct = new LoanProduct();
        newProduct.setProductCode(existingProduct.getProductCode());
        newProduct.setProductName(request.getProductName());
        newProduct.setDescription(request.getDescription());
        newProduct.setMinAmount(request.getMinAmount());
        newProduct.setMaxAmount(request.getMaxAmount());
        newProduct.setInterestRate(request.getInterestRate());
        newProduct.setInterestMethod(request.getInterestMethod());
        newProduct.setTenureMonthsOptions(request.getTenureMonthsOptions());
        newProduct.setRepaymentFrequency(request.getRepaymentFrequency());
        newProduct.setProcessingFeePct(request.getProcessingFeePct());
        newProduct.setInsurancePremiumPct(request.getInsurancePremiumPct());
        newProduct.setCycleNumber(request.getCycleNumber());
        newProduct.setMinCibilScore(request.getMinCibilScore());
        newProduct.setMinMembershipMonths(request.getMinMembershipMonths());
        newProduct.setMaxDpd(request.getMaxDpd());
        newProduct.setVersion(existingProduct.getVersion() + 1);
        newProduct.setIsActive(true);

        newProduct = loanProductRepository.save(newProduct);

        auditService.logAction("LoanProduct", newProduct.getProductId().toString(), "UPDATE", oldJson, toJson(newProduct));

        return mapToResponse(newProduct);
    }

    @Override
    @Transactional
    public LoanProductResponse activateProduct(UUID productId) {
        LoanProduct product = loanProductRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found"));

        if (product.getIsActive()) {
            throw new InvalidProductConfigurationException("Product is already active");
        }

        // Check if there is already an active product with the same code
        String code = product.getProductCode();
        loanProductRepository.findActiveByProductCode(code)
                .ifPresent(p -> {
                    throw new DuplicateResourceException("Another active loan product with code " + code + " already exists. Deactivate it first.");
                });

        product.setIsActive(true);
        product = loanProductRepository.save(product);

        auditService.logAction("LoanProduct", product.getProductId().toString(), "ACTIVATE", null, null);

        return mapToResponse(product);
    }

    @Override
    @Transactional
    public LoanProductResponse deactivateProduct(UUID productId) {
        LoanProduct product = loanProductRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found"));

        if (!product.getIsActive()) {
            throw new InvalidProductConfigurationException("Product is already inactive");
        }

        product.setIsActive(false);
        product = loanProductRepository.save(product);

        auditService.logAction("LoanProduct", product.getProductId().toString(), "DEACTIVATE", null, null);

        return mapToResponse(product);
    }

    @Override
    public LoanProductResponse getProduct(UUID productId) {
        return loanProductRepository.findById(productId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found"));
    }

    @Override
    public Page<LoanProductResponse> listProducts(Boolean isActive, String productCode, String productName, Pageable pageable) {
        Page<LoanProduct> products;
        
        if (isActive != null) {
            if (productCode != null && !productCode.isEmpty()) {
                products = loanProductRepository.findByIsActiveAndProductCodeContainingIgnoreCase(isActive, productCode, pageable);
            } else if (productName != null && !productName.isEmpty()) {
                products = loanProductRepository.findByIsActiveAndProductNameContainingIgnoreCase(isActive, productName, pageable);
            } else {
                products = loanProductRepository.findByIsActive(isActive, pageable);
            }
        } else {
            if (productCode != null && !productCode.isEmpty()) {
                products = loanProductRepository.findByProductCodeContainingIgnoreCase(productCode, pageable);
            } else if (productName != null && !productName.isEmpty()) {
                products = loanProductRepository.findByProductNameContainingIgnoreCase(productName, pageable);
            } else {
                products = loanProductRepository.findAll(pageable);
            }
        }
        
        return products.map(this::mapToResponse);
    }

    private void validateAmountRange(double min, double max) {
        if (min > max) {
            throw new InvalidProductConfigurationException("Minimum amount cannot be greater than maximum amount");
        }
    }

    private LoanProductResponse mapToResponse(LoanProduct product) {
        LoanProductResponse response = new LoanProductResponse();
        response.setProductId(product.getProductId());
        response.setProductCode(product.getProductCode());
        response.setProductName(product.getProductName());
        response.setDescription(product.getDescription());
        response.setMinAmount(product.getMinAmount());
        response.setMaxAmount(product.getMaxAmount());
        response.setInterestRate(product.getInterestRate());
        response.setInterestMethod(product.getInterestMethod());
        response.setTenureMonthsOptions(product.getTenureMonthsOptions());
        response.setRepaymentFrequency(product.getRepaymentFrequency());
        response.setProcessingFeePct(product.getProcessingFeePct());
        response.setInsurancePremiumPct(product.getInsurancePremiumPct());
        response.setCycleNumber(product.getCycleNumber());
        response.setMinCibilScore(product.getMinCibilScore());
        response.setMinMembershipMonths(product.getMinMembershipMonths());
        response.setMaxDpd(product.getMaxDpd());
        response.setVersion(product.getVersion());
        response.setIsActive(product.getIsActive());
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());
        return response;
    }
    
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
