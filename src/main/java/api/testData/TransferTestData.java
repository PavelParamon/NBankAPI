package api.testData;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class TransferTestData {

    public static Stream<Arguments> methodSourceForNegativeTransferAmount() {
        return Stream.of(Arguments.of(
                        0f, "Transfer amount must be at least 0.01"),
                Arguments.of(
                        10000.01f, "Transfer amount cannot exceed 10000"),
                Arguments.of(
                        -1f, "Transfer amount must be at least 0.01"));
    }
}
