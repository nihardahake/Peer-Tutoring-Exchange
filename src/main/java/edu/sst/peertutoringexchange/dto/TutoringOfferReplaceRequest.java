package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record TutoringOfferReplaceRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotEmpty Set<String> tags,
        @NotNull Long ownerId
) {}
