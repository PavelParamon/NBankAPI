package api.dao.expected;


public record ExpectedTransactionDB(
        float amount,
        String type,
        long accountId,
        long relatedAccountId
) {
}
