package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record TimeSlotCreateRequest(
        @NotNull @Future LocalDateTime startTime,
        @NotNull @Future LocalDateTime endTime
) {}
