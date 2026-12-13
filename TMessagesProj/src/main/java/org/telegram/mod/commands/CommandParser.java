package org.telegram.mod.commands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Recognizes only complete commands, so ordinary messages are never swallowed. */
public final class CommandParser {
    public static final int MAX_MUTE_SECONDS = 3600;
    private static final Pattern MUTE = Pattern.compile("\\.mute ?(\\d{1,4})");
    private static final Pattern ANIM = Pattern.compile("\\.anim (.+)");

    private CommandParser() {
    }

    /** Seconds for «.mute10», or -1 when the text is not that command. */
    public static int muteSeconds(String text) {
        Matcher m = MUTE.matcher(text == null ? "" : text.trim());
        if (!m.matches()) return -1;
        int seconds = Integer.parseInt(m.group(1));
        return seconds >= 1 && seconds <= MAX_MUTE_SECONDS ? seconds : -1;
    }

    /** Animation name for «.anim name», or null. */
    public static String animationName(String text) {
        Matcher m = ANIM.matcher(text == null ? "" : text.trim());
        return m.matches() ? m.group(1).trim() : null;
    }
}
