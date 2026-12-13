package org.telegram.mod.folders;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Local, unlimited, nestable chat folders. Pure Java: nothing here talks to Telegram or Android. */
public final class FolderTree {
    public static final int ROOT = 0;
    public static final int AUTO_PRIVATE = 1;
    public static final int AUTO_BOTS = 2;
    public static final int AUTO_GROUPS = 4;
    public static final int AUTO_CHANNELS = 8;
    /** Narrows automatically added chats to the unread ones. */
    public static final int ONLY_UNREAD = 16;

    public static final class Folder {
        public final int id;
        int parentId;
        String name;
        int color;
        int autoTypes;
        String words = "";
        final Set<Long> chats = new LinkedHashSet<>();

        Folder(int id, int parentId, String name) {
            this.id = id;
            this.parentId = parentId;
            this.name = name;
        }

        public int parentId() { return parentId; }
        public String name() { return name; }
        public int color() { return color; }
        public int autoTypes() { return autoTypes; }
        public String words() { return words; }
        public List<Long> chats() { return new ArrayList<>(chats); }
    }

    private final List<Folder> folders = new ArrayList<>();
    private int nextId = 1;

    public Folder get(int id) {
        for (Folder folder : folders) {
            if (folder.id == id) return folder;
        }
        return null;
    }

    public List<Folder> children(int parentId) {
        List<Folder> result = new ArrayList<>();
        for (Folder folder : folders) {
            if (folder.parentId == parentId) result.add(folder);
        }
        return result;
    }

    public List<Folder> all() {
        return new ArrayList<>(folders);
    }

    /** Returns null when the name is blank or the parent does not exist. */
    public Folder create(int parentId, String name) {
        if (name == null || name.trim().isEmpty() || parentId != ROOT && get(parentId) == null) return null;
        Folder folder = new Folder(nextId++, parentId, name.trim());
        folders.add(folder);
        return folder;
    }

    public void rename(int id, String name) {
        Folder folder = get(id);
        if (folder != null && name != null && !name.trim().isEmpty()) folder.name = name.trim();
    }

    public void setColor(int id, int color) {
        Folder folder = get(id);
        if (folder != null) folder.color = color;
    }

    public void toggleAutoType(int id, int type) {
        Folder folder = get(id);
        if (folder != null) folder.autoTypes ^= type;
    }

    /** Chats whose name contains one of these comma-separated words are added automatically. */
    public void setWords(int id, String words) {
        Folder folder = get(id);
        if (folder != null && words != null) folder.words = words.trim();
    }

    /** Removes the folder and everything nested in it. Chats themselves are not affected. */
    public void delete(int id) {
        for (Folder child : children(id)) delete(child.id);
        Folder folder = get(id);
        if (folder != null) folders.remove(folder);
    }

    /** Swaps the folder with its previous (step -1) or next (step 1) sibling. */
    public void shift(int id, int step) {
        Folder folder = get(id);
        if (folder == null) return;
        List<Folder> siblings = children(folder.parentId);
        int target = siblings.indexOf(folder) + step;
        if (target < 0 || target >= siblings.size()) return;
        int a = folders.indexOf(folder);
        int b = folders.indexOf(siblings.get(target));
        folders.set(a, folders.get(b));
        folders.set(b, folder);
    }

    public void addChat(int id, long chatId) {
        Folder folder = get(id);
        if (folder != null) folder.chats.add(chatId);
    }

    public void removeChat(int id, long chatId) {
        Folder folder = get(id);
        if (folder != null) folder.chats.remove(chatId);
    }

    public void moveChat(int from, int to, long chatId) {
        if (get(from) == null || get(to) == null || from == to) return;
        addChat(to, chatId);
        removeChat(from, chatId);
    }

    public String serialize() {
        StringBuilder out = new StringBuilder();
        for (Folder folder : folders) {
            out.append(folder.id).append('\t').append(folder.parentId).append('\t')
                    .append(folder.color).append('\t').append(folder.autoTypes).append('\t')
                    .append(encode(folder.name)).append('\t');
            boolean first = true;
            for (long chat : folder.chats) {
                if (!first) out.append(',');
                out.append(chat);
                first = false;
            }
            out.append('\t').append(encode(folder.words)).append('\n');
        }
        return out.toString();
    }

    /** Damaged lines are skipped; folders with a missing or cyclic parent move to the root. */
    public static FolderTree parse(String data) {
        FolderTree tree = new FolderTree();
        if (data == null) return tree;
        Map<Integer, Folder> byId = new HashMap<>();
        for (String line : data.split("\n")) {
            String[] p = line.split("\t", -1);
            if (p.length != 6 && p.length != 7) continue;
            try {
                int id = Integer.parseInt(p[0]);
                if (id <= ROOT || byId.containsKey(id)) continue;
                Folder folder = new Folder(id, Integer.parseInt(p[1]), decode(p[4]));
                folder.color = Integer.parseInt(p[2]);
                folder.autoTypes = Integer.parseInt(p[3]);
                if (p.length == 7) folder.words = decode(p[6]);
                for (String chat : p[5].split(",")) {
                    if (!chat.isEmpty()) folder.chats.add(Long.parseLong(chat));
                }
                byId.put(id, folder);
                tree.folders.add(folder);
                tree.nextId = Math.max(tree.nextId, id + 1);
            } catch (IllegalArgumentException ignore) {
                // damaged line
            }
        }
        for (Folder folder : tree.folders) {
            Set<Integer> seen = new HashSet<>();
            Folder current = folder;
            while (current != null && current.parentId != ROOT) {
                if (!seen.add(current.id) || !byId.containsKey(current.parentId)) {
                    current.parentId = ROOT;
                    break;
                }
                current = byId.get(current.parentId);
            }
        }
        return tree;
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new AssertionError(e);
        }
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new AssertionError(e);
        }
    }
}
