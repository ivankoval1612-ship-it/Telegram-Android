package org.telegram.mod.notifications;

import java.util.Locale;

/** Comma-separated words; a message containing any of them is silenced. */
public final class KeywordFilter {

    private KeywordFilter() {
    }

    public static boolean matches(String words, String message) {
        if (words == null || message == null) return false;
        String text = message.toLowerCase(Locale.ROOT).replace('ё', 'е');
        for (String word : words.split(",")) {
            String w = word.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
            if (!w.isEmpty() && text.contains(w)) return true;
        }
        return false;
    }
}
