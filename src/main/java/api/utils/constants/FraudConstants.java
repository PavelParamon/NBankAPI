package api.utils.constants;

public abstract class FraudConstants {
    public static final String MESSAGE_SUCCESS_FRAUD_CHECK = "Transfer approved and processed immediately";
    public static final String MESSAGE_REJECTED_FRAUD_CHECK = "Transfer requires manual review";
    public static final String MESSAGE_VERIFICATION_FRAUD_CHECK = "Additional verification required";

    public static final String DECISION_SUCCESS_FRAUD_CHECK = "APPROVED";
    public static final String DECISION_MANUAL_FRAUD_CHECK = "MANUAL_REVIEW_REQUIRED";
    public static final String DECISION_VERIFICATION_FRAUD_CHECK = "VERIFICATION_REQUIRED";

    public static final String STATUS_SUCCESS_FRAUD_CHECK = "SUCCESS";
    public static final String STATUS_REJECTED_FRAUD_CHECK = "REJECTED";

    public static final String REASON_LOW_FRAUD_CHECK = "Low risk transaction";
    public static final String REASON_HIGH_FRAUD_CHECK = "High risk transaction";


}
