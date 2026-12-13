package org.telegram.mod.bookmarks;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/** Bookmarks stay on the device, separately for every account. */
public final class BookmarkStore {

    private BookmarkStore() {
    }

    public static BookmarkList load(long userId) {
        return BookmarkList.parse(preferences().getString("list_" + userId, ""));
    }

    public static void save(long userId, BookmarkList list) {
        preferences().edit().putString("list_" + userId, list.serialize()).apply();
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegram_mod_bookmarks", Context.MODE_PRIVATE);
    }
}
