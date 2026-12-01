package common.annotations.fraud;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({})
public @interface FraudCheckSettingsMock {
    int httpStatus() default 200;

    int port() default 9090;

    String endpoint() default "/fraud-check";
}
