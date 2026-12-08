package com.microfinance.lending.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.MeetingStatus;
import com.microfinance.lending.enums.MembershipStatus;
import com.microfinance.lending.exception.InvalidGroupSizeException;
import com.microfinance.lending.exception.InvalidMembershipException;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.JlgService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
public class JlgServiceImpl implements JlgService {

    private final JlgGroupRepository jlgGroupRepository;
    private final JlgMemberRepository jlgMemberRepository;
    private final JlgMeetingRepository jlgMeetingRepository;
    private final JlgAttendanceRepository jlgAttendanceRepository;
    private final JlgConsensusRepository jlgConsensusRepository;
    private final JlgGuaranteeRepository jlgGuaranteeRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final BorrowerRepository borrowerRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public JlgServiceImpl(JlgGroupRepository jlgGroupRepository,
                          JlgMemberRepository jlgMemberRepository,
                          JlgMeetingRepository jlgMeetingRepository,
                          JlgAttendanceRepository jlgAttendanceRepository,
                          JlgConsensusRepository jlgConsensusRepository,
                          JlgGuaranteeRepository jlgGuaranteeRepository,
                          BranchRepository branchRepository,
                          UserRepository userRepository,
                          BorrowerRepository borrowerRepository,
                          AuditService auditService,
                          ObjectMapper objectMapper) {
        this.jlgGroupRepository = jlgGroupRepository;
        this.jlgMemberRepository = jlgMemberRepository;
        this.jlgMeetingRepository = jlgMeetingRepository;
        this.jlgAttendanceRepository = jlgAttendanceRepository;
        this.jlgConsensusRepository = jlgConsensusRepository;
        this.jlgGuaranteeRepository = jlgGuaranteeRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.borrowerRepository = borrowerRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public JlgResponse createJlg(CreateJlgRequest request, String username) {
        User loanOfficer = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        JlgGroup group = new JlgGroup();
        group.setGroupType(request.getGroupType());
        group.setGroupName(request.getGroupName());
        group.setBranch(branch);
        group.setLoanOfficer(loanOfficer);
        group.setFormationDate(LocalDate.now());
        group.setMeetingDay(request.getMeetingDay());
        group.setMeetingFrequency(request.getMeetingFrequency());
        group.setIsActive(true);

        JlgGroup savedGroup = jlgGroupRepository.save(group);

        auditService.logAction("loan_groups", savedGroup.getGroupId().toString(), "CREATE_JLG", loanOfficer.getId(), null, mapToJson(savedGroup));

        return mapToResponse(savedGroup);
    }

    @Override
    @Transactional(readOnly = true)
    public JlgResponse getJlg(UUID groupId) {
        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));
        return mapToResponse(group);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JlgResponse> searchJlgs(Pageable pageable) {
        return jlgGroupRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public void addMember(UUID groupId, AddMemberRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

        Borrower borrower = borrowerRepository.findById(request.getBorrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));

        int currentMembers = jlgMemberRepository.countByGroup_GroupIdAndStatus(groupId, MembershipStatus.ACTIVE);
        if (currentMembers >= 10) {
            throw new InvalidGroupSizeException("A JLG cannot have more than 10 active members.");
        }

        if (jlgMemberRepository.existsByBorrower_IdAndStatus(borrower.getId(), MembershipStatus.ACTIVE)) {
            throw new InvalidMembershipException("Borrower is already an active member of a JLG.");
        }

        JlgMember member = new JlgMember();
        member.setGroup(group);
        member.setBorrower(borrower);
        member.setJoinedDate(LocalDate.now());
        member.setStatus(MembershipStatus.ACTIVE);

        JlgMember savedMember = jlgMemberRepository.save(member);

        auditService.logAction("group_members", savedMember.getMembershipId().toString(), "ADD_JLG_MEMBER", user.getId(), null, mapToJson(savedMember));
    }

    @Override
    @Transactional
    public void removeMember(UUID groupId, UUID borrowerId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

        JlgMember member = jlgMemberRepository.findByGroup_GroupIdAndBorrower_IdAndStatus(
                        groupId, borrowerId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Active membership not found for this borrower in the JLG"));

        if (group.getGroupLeader() != null && group.getGroupLeader().getId().equals(borrowerId)) {
            throw new InvalidMembershipException("Cannot remove the group leader. Assign a new leader first.");
        }

        member.setStatus(MembershipStatus.INACTIVE);
        member.setLeftDate(LocalDate.now());

        jlgMemberRepository.save(member);

        auditService.logAction("group_members", member.getMembershipId().toString(), "REMOVE_JLG_MEMBER", user.getId(), null, "{\"status\":\"INACTIVE\"}");
    }

    @Override
    @Transactional
    public void assignLeader(UUID groupId, AssignLeaderRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

        Borrower leader = borrowerRepository.findById(request.getLeaderBorrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));

        boolean isMember = jlgMemberRepository.findByGroup_GroupIdAndBorrower_IdAndStatus(
                groupId, leader.getId(), MembershipStatus.ACTIVE).isPresent();

        if (!isMember) {
            throw new InvalidMembershipException("Group leader must be an active member of the JLG.");
        }

        group.setGroupLeader(leader);
        jlgGroupRepository.save(group);

        auditService.logAction("loan_groups", group.getGroupId().toString(), "ASSIGN_JLG_LEADER", user.getId(), null, "{\"leaderId\":\"" + leader.getId() + "\"}");
    }

    @Override
    @Transactional
    public void recordGrt(UUID groupId, GrtRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

        int currentMembers = jlgMemberRepository.countByGroup_GroupIdAndStatus(groupId, MembershipStatus.ACTIVE);
        if (currentMembers < 4) {
            throw new InvalidGroupSizeException("A JLG must have at least 4 active members to undergo GRT.");
        }

        group.setGrtStatus(request.getStatus());
        group.setGrtDate(request.getGrtDate() != null ? request.getGrtDate() : LocalDate.now());
        jlgGroupRepository.save(group);

        auditService.logAction("loan_groups", group.getGroupId().toString(), "RECORD_GRT", user.getId(), null, "{\"grtStatus\":\"" + request.getStatus() + "\"}");
    }

    @Override
    @Transactional
    public void recordCohesion(UUID groupId, CohesionRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

        group.setCohesionScore(request.getScore());
        jlgGroupRepository.save(group);

        auditService.logAction("loan_groups", group.getGroupId().toString(), "RECORD_COHESION", user.getId(), null, "{\"cohesionScore\":" + request.getScore() + "}");
    }

    @Override
    @Transactional
    public void createMeeting(UUID groupId, CreateMeetingRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

        User facilitator = null;
        if (request.getFacilitatorId() != null) {
            facilitator = userRepository.findById(request.getFacilitatorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Facilitator not found"));
        } else {
            facilitator = user;
        }

        JlgMeeting meeting = new JlgMeeting();
        meeting.setGroup(group);
        meeting.setMeetingDate(request.getMeetingDate());
        meeting.setMeetingType(request.getMeetingType());
        meeting.setLocation(request.getLocation());
        meeting.setFacilitator(facilitator);
        meeting.setStatus(MeetingStatus.SCHEDULED);

        jlgMeetingRepository.save(meeting);
    }

    @Override
    @Transactional
    public void recordAttendance(UUID groupId, UUID meetingId, RecordAttendanceRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgMeeting meeting = jlgMeetingRepository.findById(meetingId)
                .orElseThrow(() -> new ResourceNotFoundException("Meeting not found"));

        if (!meeting.getGroup().getGroupId().equals(groupId)) {
            throw new ResourceNotFoundException("Meeting does not belong to the specified JLG");
        }

        Borrower borrower = borrowerRepository.findById(request.getBorrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));

        if (jlgAttendanceRepository.existsByMeeting_MeetingIdAndMember_Id(meetingId, borrower.getId())) {
            throw new InvalidMembershipException("Attendance already recorded for this member in this meeting.");
        }

        JlgAttendance attendance = new JlgAttendance();
        attendance.setMeeting(meeting);
        attendance.setMember(borrower);
        attendance.setStatus(request.getStatus());

        jlgAttendanceRepository.save(attendance);
    }

    @Override
    @Transactional
    public void recordConsensus(UUID groupId, ConsensusRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

        JlgConsensus consensus = new JlgConsensus();
        consensus.setGroup(group);
        consensus.setDecision(request.getDecision());
        consensus.setDecisionDate(request.getDecisionDate());
        consensus.setResult(request.getResult());
        consensus.setRemarks(request.getRemarks());

        if (request.getParticipatingMembers() != null && !request.getParticipatingMembers().isEmpty()) {
            consensus.setParticipatingMembers(mapToJson(request.getParticipatingMembers()));
        }

        jlgConsensusRepository.save(consensus);
    }

    @Override
    @Transactional
    public void recordGuarantee(UUID groupId, GuaranteeRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

        Borrower guarantor = borrowerRepository.findById(request.getGuarantorId())
                .orElseThrow(() -> new ResourceNotFoundException("Guarantor not found"));

        Borrower guaranteed = borrowerRepository.findById(request.getGuaranteedBorrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("Guaranteed borrower not found"));

        JlgGuarantee guarantee = new JlgGuarantee();
        guarantee.setGroup(group);
        guarantee.setGuarantor(guarantor);
        guarantee.setGuaranteedBorrower(guaranteed);
        guarantee.setGuaranteeDate(request.getGuaranteeDate());
        guarantee.setStatus(request.getStatus());
        guarantee.setConsentMetadata(request.getConsentMetadata());

        jlgGuaranteeRepository.save(guarantee);
    }

    @Override
    @Transactional
    public void markGroupGraduated(UUID groupId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JlgGroup group = jlgGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

        if (group.getGraduationStatus() == com.microfinance.lending.enums.GraduationStatus.GRADUATED) {
            throw new IllegalArgumentException("Group is already graduated");
        }

        group.setGraduationStatus(com.microfinance.lending.enums.GraduationStatus.GRADUATED);
        group.setGraduationDate(LocalDate.now());

        jlgGroupRepository.save(group);

        auditService.logAction("jlg_groups", groupId.toString(), "MARK_GRADUATED", user.getId(), null, null);
    }


    private JlgResponse mapToResponse(JlgGroup group) {
        JlgResponse response = new JlgResponse();
        response.setGroupId(group.getGroupId());
        response.setGroupType(group.getGroupType());
        response.setGroupName(group.getGroupName());
        
        if (group.getGroupLeader() != null) {
            response.setGroupLeaderId(group.getGroupLeader().getId());
            response.setGroupLeaderName(group.getGroupLeader().getFullName());
        }
        
        response.setBranchId(group.getBranch().getId());
        response.setLoanOfficerId(group.getLoanOfficer().getId());
        response.setLoanOfficerName(group.getLoanOfficer().getUsername());
        
        response.setFormationDate(group.getFormationDate());
        response.setGrtDate(group.getGrtDate());
        response.setGrtStatus(group.getGrtStatus());
        response.setCohesionScore(group.getCohesionScore());
        response.setIsActive(group.getIsActive());
        response.setMeetingDay(group.getMeetingDay());
        response.setMeetingFrequency(group.getMeetingFrequency());
        response.setGraduationStatus(group.getGraduationStatus());
        response.setGraduationDate(group.getGraduationDate());
        return response;
    }

    private String mapToJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}
