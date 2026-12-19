package common.storage;

import api.dto.admin.CreateUserResponse;

import java.util.LinkedHashMap;

public class UserContext {

    private static final ThreadLocal<LinkedHashMap<CreateUserResponse, String>> TOKEN =
        ThreadLocal.withInitial(LinkedHashMap::new);

    public static void setToken(CreateUserResponse request, String token) {
        TOKEN.get().put(request, token);
    }

    public static String getToken(CreateUserResponse user) {
        return TOKEN.get().get(user);
    }

    public static CreateUserResponse getUser(int number) {
        return TOKEN.get().keySet().stream()
                    .skip(number - 1)
                    .findFirst()
                    .orElseThrow(() -> new IndexOutOfBoundsException("Invalid number: " + number));
    }

    public static void clearToken() {
        TOKEN.remove();
    }
}