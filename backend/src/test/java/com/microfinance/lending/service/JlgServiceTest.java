package com.microfinance.lending.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.AddMemberRequest;
import com.microfinance.lending.entity.Borrower;
import com.microfinance.lending.entity.JlgGroup;
import com.microfinance.lending.entity.JlgMember;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.enums.MembershipStatus;
import com.microfinance.lending.exception.InvalidGroupSizeException;
import com.microfinance.lending.exception.InvalidMembershipException;
import com.microfinance.lending.repository.BorrowerRepository;
import com.microfinance.lending.repository.JlgGroupRepository;
import com.microfinance.lending.repository.JlgMemberRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.service.impl.JlgServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JlgServiceTest {

    private JlgGroupRepository jlgGroupRepository;
    private JlgMemberRepository jlgMemberRepository;
    private UserRepository userRepository;
    private BorrowerRepository borrowerRepository;
    private AuditService auditService;
    private ObjectMapper objectMapper;

    private JlgService jlgService;

    @BeforeEach
    void setUp() {
        jlgGroupRepository = mock(JlgGroupRepository.class);
        jlgMemberRepository = mock(JlgMemberRepository.class);
        userRepository = mock(UserRepository.class);
        borrowerRepository = mock(BorrowerRepository.class);
        auditService = mock(AuditService.class);
        objectMapper = new ObjectMapper();

        jlgService = new JlgServiceImpl(
                jlgGroupRepository, jlgMemberRepository, mock(com.microfinance.lending.repository.JlgMeetingRepository.class),
                mock(com.microfinance.lending.repository.JlgAttendanceRepository.class), mock(com.microfinance.lending.repository.JlgConsensusRepository.class),
                mock(com.microfinance.lending.repository.JlgGuaranteeRepository.class), mock(com.microfinance.lending.repository.BranchRepository.class),
                userRepository, borrowerRepository, auditService, objectMapper
        );
    }

    @Test
    void addMember_exceedsMaxSize_throwsInvalidGroupSizeException() {
        UUID groupId = UUID.randomUUID();
        AddMemberRequest request = new AddMemberRequest();
        request.setBorrowerId(UUID.randomUUID());

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");

        JlgGroup group = new JlgGroup();
        group.setGroupId(groupId);

        Borrower borrower = new Borrower();
        borrower.setId(request.getBorrowerId());

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(jlgGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(borrowerRepository.findById(request.getBorrowerId())).thenReturn(Optional.of(borrower));
        
        when(jlgMemberRepository.countByGroup_GroupIdAndStatus(groupId, MembershipStatus.ACTIVE)).thenReturn(10);

        assertThrows(InvalidGroupSizeException.class, () -> jlgService.addMember(groupId, request, "testuser"));
    }

    @Test
    void addMember_alreadyMember_throwsInvalidMembershipException() {
        UUID groupId = UUID.randomUUID();
        AddMemberRequest request = new AddMemberRequest();
        request.setBorrowerId(UUID.randomUUID());

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");

        JlgGroup group = new JlgGroup();
        group.setGroupId(groupId);

        Borrower borrower = new Borrower();
        borrower.setId(request.getBorrowerId());

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(jlgGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(borrowerRepository.findById(request.getBorrowerId())).thenReturn(Optional.of(borrower));
        
        when(jlgMemberRepository.countByGroup_GroupIdAndStatus(groupId, MembershipStatus.ACTIVE)).thenReturn(5);
        when(jlgMemberRepository.existsByBorrower_IdAndStatus(borrower.getId(), MembershipStatus.ACTIVE)).thenReturn(true);

        assertThrows(InvalidMembershipException.class, () -> jlgService.addMember(groupId, request, "testuser"));
    }
}
