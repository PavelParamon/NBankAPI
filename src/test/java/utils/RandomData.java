package utils;

import org.apache.commons.lang3.RandomStringUtils;

public class RandomData {
    private RandomData() {
    }

    public static String getRandomUsername(){
        return RandomStringUtils.randomAlphabetic(15);
    }

    public static String getRandomPassword(){
        return RandomStringUtils.randomAlphabetic(2).toUpperCase() +
                RandomStringUtils.randomAlphabetic(2).toLowerCase() +
                RandomStringUtils.randomNumeric(2) + "%!";
    }
}
