package com.microfinance.lending.repository;

import com.microfinance.lending.entity.ShgCapacityBuilding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShgCapacityBuildingRepository extends JpaRepository<ShgCapacityBuilding, UUID> {
    List<ShgCapacityBuilding> findByGroup_GroupId(UUID groupId);
}
