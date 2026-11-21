package api.testData;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class DepositTestData {

    public static Stream<Arguments> methodSourceForNegativeAmountDeposit() {
        return Stream.of(Arguments.of(
                -1f, "Deposit amount must be at least 0.01"),
                Arguments.of(
                        0f, "Deposit amount must be at least 0.01"),
                Arguments.of(
                        5001f, "Deposit amount cannot exceed 5000"));
    }

    public static Stream<Arguments> methodSourceForPositiveAmountDeposit() {
        return Stream.of(Arguments.of(
                        0.01f),
                Arguments.of(
                        5000f));
    }
}
