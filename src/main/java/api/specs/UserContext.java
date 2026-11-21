package api.specs;

public class UserContext {

    private static final ThreadLocal<String> TOKEN = new ThreadLocal<>();

    public static void setToken(String token) {
        TOKEN.set(token);
    }

    static String getToken() {
        return TOKEN.get();
    }

    static void clearToken() {
        TOKEN.remove();
    }
}