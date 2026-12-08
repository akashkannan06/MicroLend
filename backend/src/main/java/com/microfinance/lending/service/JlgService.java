package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface JlgService {

    JlgResponse createJlg(CreateJlgRequest request, String username);

    JlgResponse getJlg(UUID groupId);

    Page<JlgResponse> searchJlgs(Pageable pageable);

    void addMember(UUID groupId, AddMemberRequest request, String username);

    void removeMember(UUID groupId, UUID borrowerId, String username);

    void assignLeader(UUID groupId, AssignLeaderRequest request, String username);

    void recordGrt(UUID groupId, GrtRequest request, String username);

    void recordCohesion(UUID groupId, CohesionRequest request, String username);

    void createMeeting(UUID groupId, CreateMeetingRequest request, String username);

    void recordAttendance(UUID groupId, UUID meetingId, RecordAttendanceRequest request, String username);

    void recordConsensus(UUID groupId, ConsensusRequest request, String username);

    void recordGuarantee(UUID groupId, GuaranteeRequest request, String username);

    void markGroupGraduated(UUID groupId, String username);
}
