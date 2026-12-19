package common.annotations.fraud;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static api.utils.constants.FraudConstants.DECISION_SUCCESS_FRAUD_CHECK;
import static api.utils.constants.FraudConstants.REASON_LOW_FRAUD_CHECK;
import static api.utils.constants.FraudConstants.STATUS_SUCCESS_FRAUD_CHECK;

@Retention(RetentionPolicy.RUNTIME)
@Target({})
public @interface FraudCheckResponseMock {

    String status() default STATUS_SUCCESS_FRAUD_CHECK;

    String decision() default DECISION_SUCCESS_FRAUD_CHECK;

    double riskScore() default 0.2;

    String reason() default REASON_LOW_FRAUD_CHECK;

    boolean requiresManualReview() default false;

    boolean additionalVerificationRequired() default false;
}
