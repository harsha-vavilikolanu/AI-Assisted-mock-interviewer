package com.aimock.repository;

import com.aimock.model.InterviewSession;
import com.aimock.model.InterviewTurn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewTurnRepository extends JpaRepository<InterviewTurn, Long> {
    List<InterviewTurn> findBySessionOrderByIdAsc(InterviewSession session);
}
