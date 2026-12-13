package org.telegram.mod.folders;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/** Folders are kept on the device only, separately for every account. */
public final class FolderStore {

    private FolderStore() {
    }

    public static FolderTree load(long userId) {
        return FolderTree.parse(preferences().getString("tree_" + userId, ""));
    }

    public static void save(long userId, FolderTree tree) {
        preferences().edit().putString("tree_" + userId, tree.serialize()).apply();
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegram_mod_folders", Context.MODE_PRIVATE);
    }
}
