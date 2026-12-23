package edu.sst.peertutoringexchange.dto;

import java.time.Instant;

public record NotificationResponse(Long id, String message, String type, boolean read, Instant createdAt) {}
