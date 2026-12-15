package dto.account.expected;

import dto.account.TypeTransaction;

import java.time.LocalDateTime;

public record ExpectedTransaction(
        float amount,
        TypeTransaction type,
        LocalDateTime date,
        long accountId
) {}
