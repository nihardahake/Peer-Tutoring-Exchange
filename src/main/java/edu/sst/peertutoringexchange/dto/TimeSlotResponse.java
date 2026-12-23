package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.entity.TimeSlotStatus;
import java.time.Instant;
import java.time.LocalDateTime;

public record TimeSlotResponse(Long id, Long tutorProfileId, LocalDateTime startTime,
                               LocalDateTime endTime, TimeSlotStatus status, Instant createdAt) {}
