package org.telegram.mod;

import org.telegram.messenger.LocaleController;

import java.util.Locale;

/** Mod texts follow the language chosen inside Telegram, not the phone's language. */
public final class ModText {

    private ModText() {
    }

    public static String t(String russian) {
        Locale locale = LocaleController.getInstance().getCurrentLocale();
        return Translations.get(locale == null ? "ru" : locale.getLanguage(), russian);
    }

    public static CharSequence[] all(String[] russian) {
        CharSequence[] result = new CharSequence[russian.length];
        for (int i = 0; i < russian.length; i++) result[i] = t(russian[i]);
        return result;
    }
}
