package org.telegram.mod.links;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Checks done on the phone itself: nothing is sent anywhere. */
public final class LinkAnalyzer {
    public static final int CLEAN = 0, SUSPICIOUS = 1, DANGEROUS = 2;

    public enum Reason {
        SCREAMER(SUSPICIOUS), SHORTENER(SUSPICIOUS), IP_ADDRESS(SUSPICIOUS), PUNYCODE(SUSPICIOUS),
        PROGRAM_FILE(SUSPICIOUS), MENTIONS_TELEGRAM(SUSPICIOUS),
        HIDDEN_HOST(DANGEROUS), MIXED_LETTERS(DANGEROUS), FAKE_TELEGRAM(DANGEROUS), TEXT_MISMATCH(DANGEROUS);

        public final int level;

        Reason(int level) {
            this.level = level;
        }
    }

    public static final class Result {
        public final String host;
        public final boolean telegram;
        public final List<Reason> reasons = new ArrayList<>();

        private Result(String host, boolean telegram) {
            this.host = host;
            this.telegram = telegram;
        }

        public int level() {
            int level = CLEAN;
            for (Reason reason : reasons) level = Math.max(level, reason.level);
            return level;
        }
    }

    private static final Pattern SCREAMER = Pattern.compile("screamer|jumpscare|jump-scare|скример|скрімер");
    private static final Pattern SHORTENER = Pattern.compile(
            "(^|\\.)(bit\\.ly|tinyurl\\.com|goo\\.gl|t\\.co|cutt\\.ly|is\\.gd|clck\\.ru|rb\\.gy|ow\\.ly|shorturl\\.at|u\\.to)$");
    private static final Pattern FAKE_TELEGRAM = Pattern.compile(
            "te1egram|telegrarn|teiegram|tellegram|teleqram|telegramm|telegrem|(^|[.-])t-me([.-]|$)");
    private static final Pattern DOMAIN_IN_TEXT = Pattern.compile(
            "^(?:https?://)?((?:[\\p{L}\\p{N}-]+\\.)+\\p{L}{2,})(?:[/?#:].*)?$");

    private LinkAnalyzer() {
    }

    /** Only web and tg: links are checked. */
    public static boolean isLink(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("tg:");
    }

    private static String authority(String url) {
        int start = url.indexOf("://");
        String rest = start < 0 ? url : url.substring(start + 3);
        int end = 0;
        while (end < rest.length() && "/?#\\".indexOf(rest.charAt(end)) < 0) end++;
        return rest.substring(0, end);
    }

    public static String host(String url) {
        String host = authority(url);
        host = host.substring(host.lastIndexOf('@') + 1);
        int colon = host.lastIndexOf(':');
        if (colon >= 0 && host.indexOf(']') < colon) host = host.substring(0, colon);
        while (host.endsWith(".")) host = host.substring(0, host.length() - 1);
        host = host.toLowerCase(Locale.ROOT);
        return host.startsWith("www.") ? host.substring(4) : host;
    }

    private static boolean isTelegramHost(String host) {
        for (String own : new String[]{"t.me", "telegram.me", "telegram.dog", "telegram.org"}) {
            if (host.equals(own) || host.endsWith("." + own)) return true;
        }
        return false;
    }

    /** @param shownText what the message shows in place of the address, or null */
    public static Result analyze(String url, String shownText) {
        boolean scheme = url.toLowerCase(Locale.ROOT).startsWith("tg:");
        String host = scheme ? "" : host(url);
        Result result = new Result(host, scheme || isTelegramHost(host));
        String all = (url + " " + (shownText == null ? "" : shownText)).toLowerCase(Locale.ROOT);
        if (SCREAMER.matcher(all).find()) result.reasons.add(Reason.SCREAMER);
        if (!scheme && authority(url).contains("@")) result.reasons.add(Reason.HIDDEN_HOST);
        if (shownText != null) {
            Matcher shown = DOMAIN_IN_TEXT.matcher(shownText.trim().toLowerCase(Locale.ROOT));
            if (shown.matches()) {
                String claimed = host(shown.group(1));
                boolean same = result.telegram && isTelegramHost(claimed)
                        || host.equals(claimed) || host.endsWith("." + claimed);
                if (!same) result.reasons.add(Reason.TEXT_MISMATCH);
            }
        }
        if (result.telegram) return result;
        if (SHORTENER.matcher(host).find()) result.reasons.add(Reason.SHORTENER);
        if (host.matches("\\d{1,3}(\\.\\d{1,3}){3}|\\d+|\\[.*]")) result.reasons.add(Reason.IP_ADDRESS);
        if (host.startsWith("xn--") || host.contains(".xn--")) result.reasons.add(Reason.PUNYCODE);
        for (String label : host.split("\\.")) {
            if (label.matches(".*[a-z].*") && label.matches(".*[\\u0370-\\u04ff].*")) {
                result.reasons.add(Reason.MIXED_LETTERS);
                break;
            }
        }
        if (FAKE_TELEGRAM.matcher(host).find()) result.reasons.add(Reason.FAKE_TELEGRAM);
        else if (host.contains("telegram")) result.reasons.add(Reason.MENTIONS_TELEGRAM);
        String path = url.toLowerCase(Locale.ROOT).split("[?#]", 2)[0];
        int slash = path.indexOf('/', path.indexOf("://") + 3);
        if (slash >= 0 && path.substring(slash).matches(".*\\.(apk|exe|scr|bat|cmd|msi|vbs|jar)")) result.reasons.add(Reason.PROGRAM_FILE);
        return result;
    }

    /** Verdict from the number of antivirus engines that flagged the address. */
    public static int levelFor(int malicious, int suspicious) {
        if (malicious >= 2) return DANGEROUS;
        return malicious > 0 || suspicious > 0 ? SUSPICIOUS : CLEAN;
    }
}
