package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Size;
import java.util.Set;

public record TutoringOfferPatchRequest(
        @Size(min = 1) String title,
        @Size(min = 1) String description,
        Set<String> tags,
        Long ownerId
) {}
