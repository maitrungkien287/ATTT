package ATTT;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Map;

public class AuthService {
    private final UserStore store = new UserStore();
    private final SecureRandom rng = new SecureRandom();

    // hash = MD5( saltHex + ":" + password )
    private String hashPassword(String saltHex, String password) {
        String material = saltHex + ":" + password;
        MD5 md5 = new MD5();
        byte[] data = material.getBytes(StandardCharsets.UTF_8);
        md5.update(data, 0, data.length);
        return md5.hexdigest();
    }

    public String register(String username, String password, String confirm) throws Exception {
        username = username == null ? "" : username.trim();

        if (!MD5.selfTest()) {
            return "MD5 self-test FAILED (code sai).";
        }

        if (username.isEmpty()) return "Vui lòng nhập username.";
        if (!username.matches("[A-Za-z0-9_.-]{3,20}")) {
            return "Username 3-20 ký tự, chỉ gồm chữ/số/._-";
        }
        if (password == null || password.length() < 4) return "Password tối thiểu 4 ký tự.";
        if (!password.equals(confirm)) return "Password xác nhận không khớp.";

        Map<String, UserStore.UserRec> users = store.load();
        if (users.containsKey(username)) return "Username đã tồn tại.";

        byte[] salt = new byte[16];
        rng.nextBytes(salt);
        String saltHex = toHex(salt);

        String hashHex = hashPassword(saltHex, password);
        store.append(new UserStore.UserRec(username, saltHex, hashHex));

        return "Đăng ký thành công ✅";
    }

    public String login(String username, String password) throws Exception {
        username = username == null ? "" : username.trim();

        if (username.isEmpty()) return "Vui lòng nhập username.";
        if (password == null) password = "";

        Map<String, UserStore.UserRec> users = store.load();
        UserStore.UserRec rec = users.get(username);
        if (rec == null) return "Sai username hoặc password.";

        String computed = hashPassword(rec.saltHex, password);

        return constantTimeEqualsIgnoreCase(computed, rec.hashHex)
                ? "Đăng nhập thành công ✅"
                : "Sai username hoặc password ❌";
    }

    private static String toHex(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) sb.append(String.format("%02x", x & 0xff));
        return sb.toString();
    }

    private static boolean constantTimeEqualsIgnoreCase(String a, String b) {
        if (a == null || b == null) return false;
        if (a.length() != b.length()) return false;

        int r = 0;
        for (int i = 0; i < a.length(); i++) {
            char ca = Character.toLowerCase(a.charAt(i));
            char cb = Character.toLowerCase(b.charAt(i));
            r |= (ca ^ cb);
        }
        return r == 0;
    }
}
