package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SessionRequestCreateRequest(
        @NotNull Long timeSlotId,
        @Size(max = 1000) String topic
) {}
