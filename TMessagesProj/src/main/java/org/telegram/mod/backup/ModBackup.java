package org.telegram.mod.backup;

import android.util.Base64;

import org.telegram.mod.ModFlags;
import org.telegram.mod.bookmarks.BookmarkList;
import org.telegram.mod.bookmarks.BookmarkStore;
import org.telegram.mod.camera.RoundCameraPreference;
import org.telegram.mod.folders.FolderStore;
import org.telegram.mod.folders.FolderTree;
import org.telegram.mod.notifications.NotificationRules;
import org.telegram.mod.notifications.QuietHours;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/** Mod settings, folders and bookmarks as one password-protected string. No account data. */
public final class ModBackup {
    private static final String PREFIX = "TGMOD1:";

    private ModBackup() {
    }

    public static String create(long userId, char[] password) throws Exception {
        String data = line("camera", String.valueOf(RoundCameraPreference.get()))
                + line("quiet", String.valueOf(QuietHours.isEnabled()))
                + line("quiet_start", String.valueOf(QuietHours.start()))
                + line("quiet_end", String.valueOf(QuietHours.end()))
                + line("words", NotificationRules.keywords())
                + line(ModFlags.ASK_ROUND_CAMERA, String.valueOf(ModFlags.is(ModFlags.ASK_ROUND_CAMERA)))
                + line(ModFlags.HIDE_NOTIFICATION_TEXT, String.valueOf(ModFlags.is(ModFlags.HIDE_NOTIFICATION_TEXT)))
                + line("folders", FolderStore.load(userId).serialize())
                + line("bookmarks", BookmarkStore.load(userId).serialize());
        return PREFIX + Base64.encodeToString(BackupCrypto.encrypt(data, password), Base64.NO_WRAP);
    }

    public static void restore(long userId, String backup, char[] password) throws Exception {
        if (backup == null || !backup.trim().startsWith(PREFIX)) throw new IllegalArgumentException("not a backup");
        String data = BackupCrypto.decrypt(Base64.decode(backup.trim().substring(PREFIX.length()), Base64.NO_WRAP), password);
        Map<String, String> values = new HashMap<>();
        for (String line : data.split("\n")) {
            int tab = line.indexOf('\t');
            if (tab > 0) values.put(line.substring(0, tab), URLDecoder.decode(line.substring(tab + 1), "UTF-8"));
        }
        RoundCameraPreference.set(Integer.parseInt(values.get("camera")));
        QuietHours.setEnabled(Boolean.parseBoolean(values.get("quiet")));
        QuietHours.setStart(Integer.parseInt(values.get("quiet_start")));
        QuietHours.setEnd(Integer.parseInt(values.get("quiet_end")));
        NotificationRules.setKeywords(values.get("words"));
        ModFlags.set(ModFlags.ASK_ROUND_CAMERA, Boolean.parseBoolean(values.get(ModFlags.ASK_ROUND_CAMERA)));
        ModFlags.set(ModFlags.HIDE_NOTIFICATION_TEXT, Boolean.parseBoolean(values.get(ModFlags.HIDE_NOTIFICATION_TEXT)));
        FolderStore.save(userId, FolderTree.parse(values.get("folders")));
        BookmarkStore.save(userId, BookmarkList.parse(values.get("bookmarks")));
    }

    private static String line(String key, String value) throws Exception {
        return key + '\t' + URLEncoder.encode(value, "UTF-8") + '\n';
    }
}
