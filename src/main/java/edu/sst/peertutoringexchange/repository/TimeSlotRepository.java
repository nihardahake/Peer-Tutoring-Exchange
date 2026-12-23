package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TimeSlot;
import edu.sst.peertutoringexchange.entity.TimeSlotStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    List<TimeSlot> findByTutorProfile_Id(Long tutorProfileId);
    List<TimeSlot> findByStatusAndStartTimeAfter(TimeSlotStatus status, LocalDateTime now);

    @Query("""
            select s from TimeSlot s
            where s.tutorProfile.id = :profileId
              and s.startTime < :endTime
              and s.endTime > :startTime
            """)
    List<TimeSlot> findOverlapping(@Param("profileId") Long profileId,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from TimeSlot s where s.id = :id")
    Optional<TimeSlot> findByIdForUpdate(@Param("id") Long id);
}
