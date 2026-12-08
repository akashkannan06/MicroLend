package com.microfinance.lending.repository;

import com.microfinance.lending.entity.JlgAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JlgAttendanceRepository extends JpaRepository<JlgAttendance, UUID> {
    boolean existsByMeeting_MeetingIdAndMember_Id(UUID meetingId, UUID borrowerId);
}
