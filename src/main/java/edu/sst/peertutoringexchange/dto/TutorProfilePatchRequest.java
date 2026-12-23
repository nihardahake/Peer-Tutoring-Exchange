package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record TutorProfilePatchRequest(
        @Size(min = 1) String name,
        @Email String email,
        String bio,
        Set<String> tags
) {}
