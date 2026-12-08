package com.microfinance.lending.repository;

import com.microfinance.lending.entity.JlgMember;
import com.microfinance.lending.enums.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JlgMemberRepository extends JpaRepository<JlgMember, UUID> {
    
    int countByGroup_GroupIdAndStatus(UUID groupId, MembershipStatus status);
    
    Optional<JlgMember> findByGroup_GroupIdAndBorrower_IdAndStatus(UUID groupId, UUID borrowerId, MembershipStatus status);
    
    boolean existsByBorrower_IdAndStatus(UUID borrowerId, MembershipStatus status);

    List<JlgMember> findByGroup_GroupIdAndStatus(UUID groupId, MembershipStatus status);
}
