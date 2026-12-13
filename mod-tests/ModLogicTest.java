import org.telegram.mod.animations.AnimationList;
import org.telegram.mod.antispam.SpamBatch;
import org.telegram.mod.links.LinkAnalyzer;
import org.telegram.mod.bookmarks.BookmarkList;
import org.telegram.mod.commands.CommandParser;
import org.telegram.mod.folders.FolderTree;
import org.telegram.mod.notifications.KeywordFilter;
import org.telegram.mod.search.SettingsSearch;
import org.telegram.mod.notifications.QuietWindow;

public final class ModLogicTest {
    private static int checks;

    private static void check(boolean ok, String what) {
        checks++;
        if (!ok) throw new AssertionError(what);
    }

    private static LinkAnalyzer.Result clean(String url) {
        return LinkAnalyzer.analyze(url, null);
    }

    public static void main(String[] args) {
        FolderTree t = new FolderTree();
        FolderTree.Folder a = t.create(FolderTree.ROOT, " Работа\tи, дом\n ");
        FolderTree.Folder b = t.create(FolderTree.ROOT, "B");
        FolderTree.Folder child = t.create(a.id, "child");
        check(t.create(FolderTree.ROOT, "  ") == null, "blank name");
        check(t.create(99, "x") == null, "missing parent");
        t.addChat(a.id, 5);
        t.addChat(a.id, -1001234567890L);
        t.addChat(a.id, 5);
        t.setColor(a.id, 3);
        t.toggleAutoType(a.id, FolderTree.AUTO_BOTS);
        check(a.chats().size() == 2, "no duplicates");

        FolderTree r = FolderTree.parse(t.serialize());
        check(r.serialize().equals(t.serialize()), "round trip");
        check(r.get(a.id).name().equals("Работа\tи, дом"), "special characters");
        check(r.get(child.id).parentId() == a.id && r.get(a.id).autoTypes() == FolderTree.AUTO_BOTS, "fields");
        check(r.create(FolderTree.ROOT, "new").id > child.id, "ids not reused after load");

        t.shift(b.id, -1);
        check(t.children(FolderTree.ROOT).get(0) == b, "shift up");
        t.shift(b.id, -1);
        check(t.children(FolderTree.ROOT).get(0) == b, "shift past edge");
        check(FolderTree.parse(t.serialize()).get(child.id).parentId() == a.id, "nesting survives reorder");

        t.moveChat(a.id, b.id, 5);
        check(!a.chats().contains(5L) && b.chats().contains(5L), "move");
        t.moveChat(a.id, 99, -1001234567890L);
        check(a.chats().contains(-1001234567890L), "move to missing folder keeps chat");

        t.delete(a.id);
        check(t.get(a.id) == null && t.get(child.id) == null && t.get(b.id) != null, "recursive delete");

        FolderTree bad = FolderTree.parse("garbage\n1\t2\t0\t0\tx\t\n2\t1\t0\t0\ty\t\n3\t77\t0\t0\tz\tabc\n4\t77\t0\t0\tq\t\n");
        check(bad.get(3) == null, "damaged line skipped");
        check(!bad.children(FolderTree.ROOT).isEmpty() && bad.get(4).parentId() == FolderTree.ROOT, "cycle and orphan repaired");

        check(QuietWindow.contains(23 * 60, 23 * 60, 7 * 60), "start inclusive");
        check(QuietWindow.contains(0, 23 * 60, 7 * 60), "over midnight");
        check(!QuietWindow.contains(7 * 60, 23 * 60, 7 * 60), "end exclusive");
        check(!QuietWindow.contains(12 * 60, 23 * 60, 7 * 60), "day");
        check(QuietWindow.contains(600, 540, 660) && !QuietWindow.contains(700, 540, 660), "same day");
        check(!QuietWindow.contains(100, 100, 100), "empty window");

        check(SettingsSearch.matches("ТИХИЕ часы", "Тихие часы: начало"), "search");
        check(!SettingsSearch.matches("кэш", "Тихие часы") && SettingsSearch.matches("  ", "x"), "search miss and blank");
        check(KeywordFilter.matches("реклама, Скидк", "Большие СКИДКИ") && !KeywordFilter.matches(" , ", "текст"), "keywords");
        check(!KeywordFilter.matches("a", null), "no text");

        BookmarkList marks = new BookmarkList();
        marks.add(5, 1, "первая\tстрока\nвторая");
        marks.add(-7, 2, new String(new char[200]).replace('\0', 'x'));
        marks.add(5, 1, "заново");
        check(marks.items().size() == 2 && marks.items().get(0).preview.equals("заново"), "bookmark replaced, newest first");
        check(marks.items().get(1).preview.length() == BookmarkList.PREVIEW_LENGTH + 1, "preview trimmed");
        check(BookmarkList.parse(marks.serialize()).serialize().equals(marks.serialize()), "bookmark round trip");
        check(BookmarkList.parse("junk\n1\t2\t%zz").items().isEmpty(), "damaged bookmarks");

        FolderTree w = new FolderTree();
        int wid = w.create(FolderTree.ROOT, "w").id;
        w.setWords(wid, " работа, дом ");
        check(FolderTree.parse(w.serialize()).get(wid).words().equals("работа, дом"), "folder words kept");
        check(FolderTree.parse("1\t0\t0\t0\told\t5\n").get(1).words().isEmpty(), "old format still loads");

        check(CommandParser.muteSeconds(".mute10") == 10 && CommandParser.muteSeconds(" .mute 5 ") == 5, "mute");
        check(CommandParser.muteSeconds(".mute") == -1 && CommandParser.muteSeconds(".mute0") == -1
                && CommandParser.muteSeconds(".mute9999") == -1 && CommandParser.muteSeconds("напиши .mute10") == -1, "not mute");
        check(CommandParser.animationName(".anim сон").equals("сон") && CommandParser.animationName(".animсон") == null, "anim");

        AnimationList anim = AnimationList.presets();
        check(anim.frames("СОН").size() == 4, "preset");
        check(anim.put("Мой", java.util.Arrays.asList("a\tb", "c")) && !anim.put("x", java.util.Arrays.asList("a"))
                && !anim.put("y", java.util.Arrays.asList("a", " ")), "validation");
        check(AnimationList.parse(anim.serialize()).serialize().equals(anim.serialize()), "anim round trip");
        anim.remove("мой");
        check(anim.frames("мой") == null, "anim removed");

        SpamBatch batch = new SpamBatch();
        check(batch.add(1) && !batch.add(2) && !batch.add(2) && !batch.add(-5), "batch scheduling");
        for (int i = 3; i <= 250; i++) batch.add(i);
        java.util.List<java.util.ArrayList<Integer>> parts = batch.drain();
        check(parts.size() == 3 && parts.get(0).size() == 100 && parts.get(2).size() == 50, "batch split");
        check(batch.drain().isEmpty() && batch.add(7), "batch reusable");

        check(clean("https://t.me/durov").telegram && clean("tg://resolve?domain=a").telegram && clean("https://name.t.me").telegram, "telegram links");
        check(!clean("https://t.me.evil.com/x").telegram && !clean("https://evil.com/?u=t.me").telegram && !clean("https://nott.me").telegram, "look-alikes are external");
        check(clean("https://example.com/page.html").level() == LinkAnalyzer.CLEAN, "ordinary site");
        check(clean("https://example.com").level() == LinkAnalyzer.CLEAN, ".com domain is not a .com file");
        check(clean("http://bit.ly/abc").level() == LinkAnalyzer.SUSPICIOUS, "shortener");
        check(clean("https://site.com/Screamer.mp4").level() == LinkAnalyzer.SUSPICIOUS, "screamer");
        check(clean("http://192.168.0.1/a.apk").level() == LinkAnalyzer.SUSPICIOUS, "ip and apk");
        check(clean("https://telegram.org@evil.com/").level() == LinkAnalyzer.DANGEROUS, "userinfo");
        check(clean("https://evil.com\\@t.me/").host.equals("evil.com"), "backslash");
        check(clean("https://te1egram.org").level() == LinkAnalyzer.DANGEROUS, "fake telegram");
        check(clean("https://g\u043eogle.com").level() == LinkAnalyzer.DANGEROUS, "mixed letters");
        check(LinkAnalyzer.analyze("https://evil.com/x", "google.com").level() == LinkAnalyzer.DANGEROUS, "text mismatch");
        check(LinkAnalyzer.analyze("https://www.google.com/x", "Google.com").level() == LinkAnalyzer.CLEAN, "text match");
        check(LinkAnalyzer.analyze("https://evil.com", "нажми сюда").level() == LinkAnalyzer.CLEAN, "plain words");
        check(LinkAnalyzer.levelFor(0, 0) == 0 && LinkAnalyzer.levelFor(1, 0) == 1 && LinkAnalyzer.levelFor(2, 0) == 2, "scan verdict");
        check(!LinkAnalyzer.isLink("@user") && !LinkAnalyzer.isLink("/start") && !LinkAnalyzer.isLink("mailto:a@b.c"), "not links");

        System.out.println("OK: " + checks + " checks");
    }
}
