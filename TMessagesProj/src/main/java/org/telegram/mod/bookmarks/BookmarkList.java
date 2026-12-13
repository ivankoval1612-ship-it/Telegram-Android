package org.telegram.mod.bookmarks;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/** Local message bookmarks, newest first. Only a short preview of the text is kept. */
public final class BookmarkList {
    public static final int PREVIEW_LENGTH = 80;

    public static final class Bookmark {
        public final long dialogId;
        public final int messageId;
        public final String preview;

        Bookmark(long dialogId, int messageId, String preview) {
            this.dialogId = dialogId;
            this.messageId = messageId;
            this.preview = preview;
        }
    }

    private final List<Bookmark> items = new ArrayList<>();

    public List<Bookmark> items() {
        return new ArrayList<>(items);
    }

    public void add(long dialogId, int messageId, String text) {
        remove(dialogId, messageId);
        String preview = text == null ? "" : text.replace('\n', ' ').trim();
        if (preview.length() > PREVIEW_LENGTH) preview = preview.substring(0, PREVIEW_LENGTH) + "…";
        items.add(0, new Bookmark(dialogId, messageId, preview));
    }

    public void remove(long dialogId, int messageId) {
        for (int i = items.size() - 1; i >= 0; i--) {
            Bookmark b = items.get(i);
            if (b.dialogId == dialogId && b.messageId == messageId) items.remove(i);
        }
    }

    public String serialize() {
        StringBuilder out = new StringBuilder();
        for (Bookmark b : items) {
            try {
                out.append(b.dialogId).append('\t').append(b.messageId).append('\t')
                        .append(URLEncoder.encode(b.preview, "UTF-8")).append('\n');
            } catch (UnsupportedEncodingException e) {
                throw new AssertionError(e);
            }
        }
        return out.toString();
    }

    public static BookmarkList parse(String data) {
        BookmarkList list = new BookmarkList();
        if (data == null) return list;
        for (String line : data.split("\n")) {
            String[] p = line.split("\t", -1);
            if (p.length != 3) continue;
            try {
                list.items.add(new Bookmark(Long.parseLong(p[0]), Integer.parseInt(p[1]), URLDecoder.decode(p[2], "UTF-8")));
            } catch (IllegalArgumentException | UnsupportedEncodingException ignore) {
                // damaged line
            }
        }
        return list;
    }
}
