package common.storage;

import api.dto.admin.CreateUserRequest;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class UserContext {

    private static final ThreadLocal<LinkedHashMap<CreateUserRequest, String>> TOKEN = ThreadLocal.withInitial(LinkedHashMap::new);

    public static void setToken(CreateUserRequest request, String token) {
        TOKEN.get().put(request, token);
    }

    public static String getToken(CreateUserRequest user) {
        return TOKEN.get().get(user);
    }

    public static CreateUserRequest getUser(int number) {
        return TOKEN.get().keySet().stream()
                .skip(number - 1)
                .findFirst()
                .orElseThrow(() -> new IndexOutOfBoundsException("Invalid number: " + number));
    }

    public static void clearToken() {
        TOKEN.remove();
    }
}