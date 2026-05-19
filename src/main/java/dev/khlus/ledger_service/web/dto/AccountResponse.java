package dev.khlus.ledger_service.web.dto;

import dev.khlus.ledger_service.model.AccountStatus;

import java.time.Instant;

public record AccountResponse(String id, Instant createdAt, AccountStatus status) {
}
