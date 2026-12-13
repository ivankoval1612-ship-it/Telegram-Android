package org.telegram.mod.animations;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Named text animations: each is a list of frames shown by editing one message. */
public final class AnimationList {
    public static final int MIN_FRAMES = 2;
    public static final int MAX_FRAMES = 20;

    private final Map<String, List<String>> items = new LinkedHashMap<>();

    public static AnimationList presets() {
        AnimationList list = new AnimationList();
        list.putPreset("сон", "😴", "🥱", "😲", "😳");
        list.putPreset("луна", "🌑", "🌒", "🌓", "🌔", "🌕", "🌖", "🌗", "🌘");
        list.putPreset("сердце", "🤍", "💛", "🧡", "❤️");
        list.putPreset("загрузка", "▱▱▱▱", "▰▱▱▱", "▰▰▱▱", "▰▰▰▱", "▰▰▰▰");
        return list;
    }

    private void putPreset(String name, String... frames) {
        List<String> values = new ArrayList<>();
        for (String frame : frames) values.add(frame);
        items.put(name, values);
    }

    public List<String> names() {
        return new ArrayList<>(items.keySet());
    }

    public List<String> frames(String name) {
        List<String> frames = items.get(key(name));
        return frames == null ? null : new ArrayList<>(frames);
    }

    /** False when the name is blank or the frames are too few, too many or blank. */
    public boolean put(String name, List<String> frames) {
        if (key(name).isEmpty() || frames.size() < MIN_FRAMES || frames.size() > MAX_FRAMES) return false;
        for (String frame : frames) {
            if (frame == null || frame.trim().isEmpty()) return false;
        }
        items.put(key(name), new ArrayList<>(frames));
        return true;
    }

    public void remove(String name) {
        items.remove(key(name));
    }

    private static String key(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    public String serialize() {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, List<String>> e : items.entrySet()) {
            out.append(encode(e.getKey()));
            for (String frame : e.getValue()) out.append('\t').append(encode(frame));
            out.append('\n');
        }
        return out.toString();
    }

    public static AnimationList parse(String data) {
        AnimationList list = new AnimationList();
        if (data == null) return list;
        for (String line : data.split("\n")) {
            String[] parts = line.split("\t");
            try {
                List<String> frames = new ArrayList<>();
                for (int i = 1; i < parts.length; i++) frames.add(URLDecoder.decode(parts[i], "UTF-8"));
                list.put(URLDecoder.decode(parts[0], "UTF-8"), frames);
            } catch (IllegalArgumentException | UnsupportedEncodingException ignore) {
                // damaged line
            }
        }
        return list;
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new AssertionError(e);
        }
    }
}
