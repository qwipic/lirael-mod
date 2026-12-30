package dev.lirael;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Реплики из lirael_lines.txt. Строки с "+" звучат только при близких отношениях. */
public class Talk {
    private static final Map<String, List<String>> LINES = new HashMap<>();

    static {
        try (var reader = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(Talk.class.getResourceAsStream("/lirael_lines.txt")), StandardCharsets.UTF_8))) {
            List<String> current = null;
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.strip();
                if (line.startsWith("[")) current = LINES.computeIfAbsent(line.substring(1, line.length() - 1), k -> new ArrayList<>());
                else if (!line.isEmpty() && current != null) current.add(line);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Не читаются реплики Лираэль", e);
        }
    }

    private final Map<String, Integer> last = new HashMap<>();
    private final Random random = new Random();

    String pick(String key, int affinity) {
        List<String> all = LINES.get(key);
        if (all == null) return null;
        List<String> ok = all.stream().filter(s -> affinity >= 2 || !s.startsWith("+")).toList();
        if (ok.isEmpty()) ok = all;
        int i = random.nextInt(ok.size());
        if (ok.size() > 1 && Integer.valueOf(i).equals(last.get(key))) i = (i + 1) % ok.size();
        last.put(key, i);
        String s = ok.get(i);
        return s.startsWith("+") ? s.substring(1) : s;
    }

    String story(int index) {
        List<String> all = LINES.get("about");
        return all.get(index % all.size());
    }
}
