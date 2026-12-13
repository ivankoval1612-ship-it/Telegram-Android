package org.telegram.mod.links;

import android.content.DialogInterface;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.mod.ModFlags;
import org.telegram.mod.ModText;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

/** Shows the flag for a tapped link before it is opened. */
public final class LinkGuard {

    private LinkGuard() {
    }

    /** True when the tap is taken over; {@code open} runs if the user decides to continue. */
    public static boolean intercept(BaseFragment fragment, String url, String shownText, Runnable open) {
        if (!ModFlags.is(ModFlags.LINK_CHECK) || !LinkAnalyzer.isLink(url) || fragment.getParentActivity() == null) {
            return false;
        }
        LinkAnalyzer.Result result = LinkAnalyzer.analyze(url, url.equals(shownText) ? null : shownText);
        String apiKey = SecretStore.load();
        // Telegram links stay on the phone: they may contain private invite codes.
        if (apiKey.isEmpty() || result.telegram) {
            show(fragment, url, result, null, open);
            return true;
        }
        boolean[] cancelled = {false};
        AlertDialog progress = new AlertDialog(fragment.getParentActivity(), AlertDialog.ALERT_TYPE_SPINNER);
        progress.setOnCancelListener(dialog -> cancelled[0] = true);
        progress.showDelayed(300);
        new Thread(() -> {
            VirusTotal.Answer answer = VirusTotal.lookup(url, apiKey);
            AndroidUtilities.runOnUIThread(() -> {
                progress.dismiss();
                if (!cancelled[0]) show(fragment, url, result, answer, open);
            });
        }, "mod-link-check").start();
        return true;
    }

    private static void show(BaseFragment fragment, String url, LinkAnalyzer.Result result, VirusTotal.Answer answer, Runnable open) {
        if (fragment.getParentActivity() == null) return;
        int level = result.level();
        StringBuilder text = new StringBuilder();
        text.append(result.telegram ? ModText.t("➤ Ведёт в Telegram") : ModText.t("🌐 Ведёт на сторонний сайт"));
        text.append("\n").append(url.length() > 300 ? url.substring(0, 300) + "…" : url).append("\n");
        for (LinkAnalyzer.Reason reason : result.reasons) {
            text.append("\n• ").append(describe(reason));
        }
        if (answer != null) {
            if (answer.status == VirusTotal.OK) {
                level = Math.max(level, LinkAnalyzer.levelFor(answer.malicious, answer.suspicious));
                text.append("\n• VirusTotal: ").append(ModText.t("опасной считают")).append(" ").append(answer.malicious)
                        .append(", ").append(ModText.t("подозрительной")).append(" ").append(answer.suspicious);
            } else {
                text.append("\n• VirusTotal: ").append(describeStatus(answer.status));
            }
        }
        if (level == LinkAnalyzer.CLEAN) {
            text.append("\n\n").append(ModText.t("Явных угроз не найдено. Это не гарантия безопасности."));
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.getParentActivity());
        builder.setTitle(level == LinkAnalyzer.DANGEROUS ? ModText.t("🔴 Опасная ссылка")
                : level == LinkAnalyzer.SUSPICIOUS ? ModText.t("🟡 Подозрительная ссылка") : ModText.t("Ссылка"));
        builder.setMessage(text);
        builder.setPositiveButton(ModText.t("Открыть"), (dialog, which) -> open.run());
        builder.setNegativeButton(ModText.t("Отмена"), null);
        if (level == LinkAnalyzer.DANGEROUS) builder.makeRed(DialogInterface.BUTTON_POSITIVE);
        fragment.showDialog(builder.create());
    }

    private static String describe(LinkAnalyzer.Reason reason) {
        switch (reason) {
            case SCREAMER: return ModText.t("Похоже на скример (по названию)");
            case SHORTENER: return ModText.t("Сокращённая ссылка: настоящий адрес скрыт");
            case IP_ADDRESS: return ModText.t("Вместо имени сайта числовой адрес");
            case PUNYCODE: return ModText.t("Необычные буквы в имени сайта");
            case PROGRAM_FILE: return ModText.t("Ссылка скачивает программу");
            case MENTIONS_TELEGRAM: return ModText.t("Сторонний сайт со словом telegram в имени");
            case HIDDEN_HOST: return ModText.t("Адрес замаскирован знаком @");
            case MIXED_LETTERS: return ModText.t("В имени сайта смешаны разные алфавиты");
            case FAKE_TELEGRAM: return ModText.t("Имя сайта подделано под Telegram");
            default: return ModText.t("Текст ссылки показывает один сайт, а ведёт на другой");
        }
    }

    private static String describeStatus(int status) {
        switch (status) {
            case VirusTotal.UNKNOWN: return ModText.t("эта ссылка ему неизвестна");
            case VirusTotal.BAD_KEY: return ModText.t("ключ не принят");
            case VirusTotal.LIMIT: return ModText.t("превышен лимит запросов");
            default: return ModText.t("не удалось проверить");
        }
    }
}
