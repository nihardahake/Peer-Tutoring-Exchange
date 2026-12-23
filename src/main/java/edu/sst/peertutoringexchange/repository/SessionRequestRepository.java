package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.SessionRequest;
import edu.sst.peertutoringexchange.entity.SessionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SessionRequestRepository extends JpaRepository<SessionRequest, Long> {
    List<SessionRequest> findByLearner_Id(Long learnerId);
    List<SessionRequest> findByTimeSlot_Id(Long slotId);
    List<SessionRequest> findByTimeSlot_TutorProfile_IdAndStatus(Long profileId, SessionStatus status);
    boolean existsByTimeSlot_IdAndStatus(Long slotId, SessionStatus status);

    @Query("""
            select r from SessionRequest r
            where r.learner.id = :learnerId
              and r.status = edu.sst.peertutoringexchange.entity.SessionStatus.CONFIRMED
              and r.timeSlot.startTime < :endTime
              and r.timeSlot.endTime > :startTime
            """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<SessionRequest> findConfirmedOverlaps(@Param("learnerId") Long learnerId,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from SessionRequest r where r.id = :id")
    Optional<SessionRequest> findByIdForUpdate(@Param("id") Long id);
}
