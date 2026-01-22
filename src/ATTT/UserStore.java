package ATTT;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class UserStore {
	private final Path file = Paths.get("src", "Login", "users.txt");

    public static class UserRec {
        public final String username;
        public final String saltHex;
        public final String hashHex;

        public UserRec(String username, String saltHex, String hashHex) {
            this.username = username;
            this.saltHex = saltHex;
            this.hashHex = hashHex;
        }
    }

    public Map<String, UserRec> load() throws IOException {
        Map<String, UserRec> map = new HashMap<>();
        if (!Files.exists(file)) return map;

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(",", -1);
            if (parts.length != 3) continue;

            String u = parts[0].trim();
            String s = parts[1].trim();
            String h = parts[2].trim();

            if (!u.isEmpty() && !s.isEmpty() && !h.isEmpty()) {
                map.put(u, new UserRec(u, s, h));
            }
        }
        return map;
    }

    public void append(UserRec rec) throws IOException {
        String line = rec.username + "," + rec.saltHex + "," + rec.hashHex + System.lineSeparator();
        Files.write(file, line.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}

