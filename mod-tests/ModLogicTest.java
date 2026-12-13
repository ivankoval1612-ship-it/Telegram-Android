import org.telegram.mod.folders.FolderTree;
import org.telegram.mod.notifications.QuietWindow;

public final class ModLogicTest {
    private static int checks;

    private static void check(boolean ok, String what) {
        checks++;
        if (!ok) throw new AssertionError(what);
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

        System.out.println("OK: " + checks + " checks");
    }
}
