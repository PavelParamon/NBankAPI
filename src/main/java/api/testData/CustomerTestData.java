package api.testData;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class CustomerTestData {

    public static Stream<Arguments> methodSourceForNegativeSetNameCustomer() {
        return Stream.of(Arguments.of(
                             "WordFirst WordSecond WordThird", "Name must contain two words with letters only"),
                         Arguments.of(
                             "WordFirst", "Name must contain two words with letters only"),
                         Arguments.of(
                             "Word1 Word2", "Name must contain two words with letters only"),
                         Arguments.of(
                             "WordFirst_WordSecond", "Name must contain two words with letters only"));
    }
}
