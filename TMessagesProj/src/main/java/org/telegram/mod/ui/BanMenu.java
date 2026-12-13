package org.telegram.mod.ui;

import org.telegram.mod.ModText;
import org.telegram.messenger.DialogObject;
import org.telegram.mod.bans.TimedBans;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.PrivacySettingsActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class BanMenu {
    private static final String[] NAMES = {"На 10 минут", "На 1 час", "На 1 день", "На 7 дней", "Без срока"};
    private static final long[] DURATIONS = {600_000L, 3_600_000L, 86_400_000L, 604_800_000L, 0};

    private BanMenu() {
    }

    public static void show(BaseFragment fragment, long userId) {
        if (fragment.getParentActivity() == null) return;
        int account = fragment.getCurrentAccount();
        long until = TimedBans.until(fragment.getUserConfig().getClientUserId(), userId);
        boolean blocked = fragment.getMessagesController().blockePeers.indexOfKey(userId) >= 0;
        List<CharSequence> items = new ArrayList<>();
        for (String name : NAMES) items.add(ModText.t(name));
        if (blocked || until > 0) items.add(ModText.t("Разбанить сейчас"));
        items.add(ModText.t("Платные сообщения (звёзды)…"));
        String title = DialogObject.getName(account, userId);
        if (until > 0) title += " · " + ModText.t("бан до") + " " + new SimpleDateFormat("d.MM HH:mm", Locale.US).format(new Date(until));
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.getParentActivity());
        builder.setTitle(title);
        builder.setItems(items.toArray(new CharSequence[0]), (dialog, which) -> {
            if (which < DURATIONS.length) {
                TimedBans.ban(account, userId, DURATIONS[which]);
            } else if (which == items.size() - 1) {
                fragment.presentFragment(new PrivacySettingsActivity());
            } else {
                TimedBans.unban(account, userId);
            }
        });
        fragment.showDialog(builder.create());
    }
}
