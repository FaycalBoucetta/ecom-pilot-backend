package com.ecompilot.repository;

import com.ecompilot.entity.AgentShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentShiftRepository extends JpaRepository<AgentShift, Long> {
    List<AgentShift> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}
