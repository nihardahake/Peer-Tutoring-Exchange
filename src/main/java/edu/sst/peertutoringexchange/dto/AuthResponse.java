package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.entity.AccountRole;

public record AuthResponse(String token, Long accountId, String fullName, String email, AccountRole role) {}
