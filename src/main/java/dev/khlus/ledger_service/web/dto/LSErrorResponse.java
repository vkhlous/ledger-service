package dev.khlus.ledger_service.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.khlus.ledger_service.exception.ErrorCode;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;

@JsonInclude(NON_NULL)
public record LSErrorResponse(ErrorCode errorCode, String message, String accountId) {
}
