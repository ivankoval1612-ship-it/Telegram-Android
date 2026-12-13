package org.telegram.mod.search;

import java.util.Locale;

/** Every word of the query must occur in the text; case and «ё» are ignored. */
public final class SettingsSearch {

    private SettingsSearch() {
    }

    public static boolean matches(String query, String text) {
        String q = normalize(query).trim();
        if (q.isEmpty()) return true;
        String t = normalize(text);
        for (String word : q.split("\\s+")) {
            if (!t.contains(word)) return false;
        }
        return true;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replace('ё', 'е');
    }
}
