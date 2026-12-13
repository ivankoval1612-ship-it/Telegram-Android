package org.telegram.mod.antispam;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Collects message ids during a burst so they are deleted in a few requests, not one each. */
public final class SpamBatch {
    public static final int MAX = 100;

    private final Set<Integer> ids = new LinkedHashSet<>();

    /** True when this id is the first one waiting, so a flush has to be scheduled. */
    public boolean add(int id) {
        if (id <= 0) return false;
        boolean wasEmpty = ids.isEmpty();
        ids.add(id);
        return wasEmpty;
    }

    public List<ArrayList<Integer>> drain() {
        List<ArrayList<Integer>> result = new ArrayList<>();
        ArrayList<Integer> current = new ArrayList<>();
        for (int id : ids) {
            current.add(id);
            if (current.size() == MAX) {
                result.add(current);
                current = new ArrayList<>();
            }
        }
        if (!current.isEmpty()) result.add(current);
        ids.clear();
        return result;
    }
}
