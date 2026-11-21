package api.dto.account.expected;

import api.dto.account.TypeTransaction;

import java.time.LocalDateTime;

public record ExpectedTransaction(
        float amount,
        TypeTransaction type,
        LocalDateTime date,
        long accountId
) {}
