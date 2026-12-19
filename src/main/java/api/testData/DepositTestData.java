package api.testData;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class DepositTestData {

    public static Stream<Arguments> methodSourceForNegativeAmountDeposit() {
        return Stream.of(Arguments.of(
                             -1f, "Invalid account or amount"),
                         Arguments.of(
                             0f, "Invalid account or amount"),
                         Arguments.of(
                             5001f, "Deposit amount exceeds the 5000 limit"));
    }

    public static Stream<Arguments> methodSourceForPositiveAmountDeposit() {
        return Stream.of(Arguments.of(
                             0.01f),
                         Arguments.of(
                             5000f));
    }
}
