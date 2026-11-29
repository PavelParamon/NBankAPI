package common.annotations.fraud;

import common.extensions.FraudCheckWireMockExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@ExtendWith(FraudCheckWireMockExtension.class)
public @interface FraudCheckMock {
    FraudCheckResponseMock response() default @FraudCheckResponseMock;

    FraudCheckSettingsMock settings() default @FraudCheckSettingsMock;
}
