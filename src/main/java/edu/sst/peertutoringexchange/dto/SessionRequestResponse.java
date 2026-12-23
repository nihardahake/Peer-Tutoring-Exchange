package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.entity.SessionStatus;
import java.time.Instant;

public record SessionRequestResponse(Long id, Long learnerId, Long timeSlotId, String topic,
                                     SessionStatus status, Instant createdAt, Instant decisionAt) {}
