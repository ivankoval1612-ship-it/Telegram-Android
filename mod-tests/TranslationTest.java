import org.telegram.mod.Translations;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Every Russian text shown by the mod must have a row in the translation table. */
public final class TranslationTest {
    public static void main(String[] args) throws IOException {
        String base = "TMessagesProj/src/main/java/org/telegram/";
        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(Paths.get(base + "mod"))) {
            walk.filter(p -> p.toString().endsWith(".java")
                    && !p.toString().endsWith("Translations.java")
                    && !p.toString().endsWith("AnimationList.java")
                    && !p.toString().endsWith("LinkAnalyzer.java")
                    && (p.toString().contains("/ui/") || p.toString().contains("/links/") || p.toString().contains("/commands/") || p.toString().contains("/camera/")))
                    .forEach(files::add);
        }
        Pattern literal = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");
        Pattern cyrillic = Pattern.compile("[А-Яа-яЁё]");
        List<String> missing = new ArrayList<>();
        int count = 0;
        for (Path file : files) {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String code = line.trim();
                if (code.startsWith("*") || code.startsWith("/")) continue;
                Matcher m = literal.matcher(line);
                for (int n = 0; m.find(); n++) {
                    String text = m.group(1).replace("\\n", "\n");
                    boolean keywords = code.startsWith("add(") && n == 1 && !line.substring(0, m.start()).endsWith("t(");
                    if (!cyrillic.matcher(text).find() || keywords) continue;
                    count++;
                    if (!Translations.has(text)) missing.add(file.getFileName() + ": " + text);
                }
            }
        }
        if (!missing.isEmpty() || count < 100) throw new AssertionError(count + " texts, missing " + missing);
        if (!Translations.get("uk", "Отмена").equals("Скасувати") || !Translations.get("de", "Отмена").equals("Cancel")
                || !Translations.get("ru", "Отмена").equals("Отмена")) throw new AssertionError("language choice");
        System.out.println("OK: " + count + " texts translated");
    }
}
