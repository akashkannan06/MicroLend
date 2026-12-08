package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.BorrowerRegistrationRequest;
import com.microfinance.lending.dto.BorrowerResponse;
import com.microfinance.lending.entity.Borrower;
import com.microfinance.lending.enums.KycStatus;
import com.microfinance.lending.exception.DuplicateResourceException;
import com.microfinance.lending.repository.BorrowerRepository;
import com.microfinance.lending.security.AadhaarHashingService;
import com.microfinance.lending.security.BrnGenerator;
import com.microfinance.lending.security.PanEncryptionService;
import com.microfinance.lending.service.BorrowerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BorrowerServiceImpl implements BorrowerService {

    private final BorrowerRepository borrowerRepository;
    private final AadhaarHashingService aadhaarHashingService;
    private final PanEncryptionService panEncryptionService;
    private final BrnGenerator brnGenerator;

    public BorrowerServiceImpl(BorrowerRepository borrowerRepository,
                               AadhaarHashingService aadhaarHashingService,
                               PanEncryptionService panEncryptionService,
                               BrnGenerator brnGenerator) {
        this.borrowerRepository = borrowerRepository;
        this.aadhaarHashingService = aadhaarHashingService;
        this.panEncryptionService = panEncryptionService;
        this.brnGenerator = brnGenerator;
    }

    @Override
    @Transactional
    public BorrowerResponse registerBorrower(BorrowerRegistrationRequest request) {
        checkDuplicate(request.getAadhaarNumber(), request.getMobile(), request.getPanNumber());

        Borrower borrower = new Borrower();
        borrower.setId(UUID.randomUUID());
        borrower.setBrn(brnGenerator.generateBrn());
        borrower.setAadhaarHash(aadhaarHashingService.hashAadhaar(request.getAadhaarNumber()));
        borrower.setPanNumber(panEncryptionService.encrypt(request.getPanNumber()));
        borrower.setFullName(request.getFullName());
        borrower.setMobile(request.getMobile());
        borrower.setDateOfBirth(request.getDateOfBirth());
        borrower.setGender(request.getGender());
        borrower.setAddressVillage(request.getAddressVillage());
        borrower.setAddressDistrict(request.getAddressDistrict());
        borrower.setAddressState(request.getAddressState());
        borrower.setPincode(request.getPincode());
        borrower.setIncomeMonthly(request.getIncomeMonthly());
        borrower.setOccupationType(request.getOccupationType());
        borrower.setHouseholdMembers(request.getHouseholdMembers());
        borrower.setHouseholdAnnualExpenses(request.getHouseholdAnnualExpenses());
        borrower.setKycStatus(KycStatus.PENDING);

        Borrower savedBorrower = borrowerRepository.save(borrower);
        return mapToResponse(savedBorrower);
    }

    @Override
    public BorrowerResponse getBorrowerById(UUID id) {
        Borrower borrower = borrowerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found"));
        return mapToResponse(borrower);
    }

    @Override
    public void checkDuplicate(String aadhaar, String mobile, String pan) {
        if (borrowerRepository.existsByMobile(mobile)) {
            throw new DuplicateResourceException("Borrower with mobile number already exists");
        }
        String aadhaarHash = aadhaarHashingService.hashAadhaar(aadhaar);
        if (borrowerRepository.existsByAadhaarHash(aadhaarHash)) {
            throw new DuplicateResourceException("Borrower with Aadhaar number already exists");
        }
        if (pan != null) {
            String encryptedPan = panEncryptionService.encrypt(pan);
            // In a real application, searching by encrypted value requires deterministic encryption like AES/ECB or IV appended to DB column for searching, 
            // since we used AES/ECB/PKCS5Padding without random IV, it will produce the same output for the same input.
            if (borrowerRepository.existsByPanNumber(encryptedPan)) {
                throw new DuplicateResourceException("Borrower with PAN number already exists");
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<BorrowerResponse> searchBorrowers(String searchTerm, org.springframework.data.domain.Pageable pageable) {
        org.springframework.data.domain.Page<Borrower> borrowers;
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            borrowers = borrowerRepository.findAll(pageable);
        } else {
            borrowers = borrowerRepository.searchBorrowers(searchTerm.trim(), pageable);
        }
        return borrowers.map(this::mapToResponse);
    }

    @Override
    @Transactional
    public BorrowerResponse updateBorrower(UUID id, com.microfinance.lending.dto.BorrowerUpdateRequest request) {
        Borrower borrower = borrowerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found"));
        
        if (request.getMobile() != null && !request.getMobile().equals(borrower.getMobile())) {
            if (borrowerRepository.existsByMobile(request.getMobile())) {
                throw new DuplicateResourceException("Borrower with mobile number already exists");
            }
            borrower.setMobile(request.getMobile());
        }

        if (request.getAddressVillage() != null) borrower.setAddressVillage(request.getAddressVillage());
        if (request.getAddressDistrict() != null) borrower.setAddressDistrict(request.getAddressDistrict());
        if (request.getAddressState() != null) borrower.setAddressState(request.getAddressState());
        if (request.getPincode() != null) borrower.setPincode(request.getPincode());
        if (request.getIncomeMonthly() != null) borrower.setIncomeMonthly(request.getIncomeMonthly());
        if (request.getOccupationType() != null) borrower.setOccupationType(request.getOccupationType());
        if (request.getHouseholdMembers() != null) borrower.setHouseholdMembers(request.getHouseholdMembers());
        if (request.getHouseholdAnnualExpenses() != null) borrower.setHouseholdAnnualExpenses(request.getHouseholdAnnualExpenses());

        Borrower savedBorrower = borrowerRepository.save(borrower);
        return mapToResponse(savedBorrower);
    }

    private BorrowerResponse mapToResponse(Borrower borrower) {
        BorrowerResponse response = new BorrowerResponse();
        response.setId(borrower.getId());
        response.setBrn(borrower.getBrn());
        response.setFullName(borrower.getFullName());
        response.setMobile(borrower.getMobile());
        response.setDateOfBirth(borrower.getDateOfBirth());
        response.setGender(borrower.getGender());
        response.setAddressVillage(borrower.getAddressVillage());
        response.setAddressDistrict(borrower.getAddressDistrict());
        response.setAddressState(borrower.getAddressState());
        response.setPincode(borrower.getPincode());
        response.setIncomeMonthly(borrower.getIncomeMonthly());
        response.setOccupationType(borrower.getOccupationType());
        response.setHouseholdMembers(borrower.getHouseholdMembers());
        response.setHouseholdAnnualExpenses(borrower.getHouseholdAnnualExpenses());
        response.setCibilScore(borrower.getCibilScore());
        response.setCreditBureauDate(borrower.getCreditBureauDate());
        response.setKycStatus(borrower.getKycStatus());
        response.setKycRejectionReason(borrower.getKycRejectionReason());
        return response;
    }

    @Override
    @Transactional
    public void deleteBorrower(UUID id) {
        if (!borrowerRepository.existsById(id)) {
            throw new com.microfinance.lending.exception.ResourceNotFoundException("Borrower not found");
        }
        borrowerRepository.deleteById(id);
    }
}
