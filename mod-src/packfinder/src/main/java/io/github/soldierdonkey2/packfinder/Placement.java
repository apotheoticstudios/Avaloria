package io.github.soldierdonkey2.packfinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Where one folder's packs go among the other selected packs: the order file, parsed into groups. An order entry
 * {@code @<pack id>} is an anchor, naming a pack this folder doesn't own; the own packs listed before it load directly
 * below it. Own packs after the last anchor, and unlisted ones, load at the top, as they all did before anchors.
 */
final class Placement {
    static final String ANCHOR = "@";

    /** Own pack ids that load directly below {@code anchor}, lowest priority first. A null anchor is the top. */
    record Group(String anchor, List<String> ids) {
    }

    private final List<Group> groups;
    private final Set<String> ownIds;

    private Placement(List<Group> groups) {
        this.groups = List.copyOf(groups);
        Set<String> ids = new LinkedHashSet<>();
        for (Group group : groups) {
            ids.addAll(group.ids());
        }
        this.ownIds = Set.copyOf(ids);
    }

    /**
     * Parses order-file entries.
     *
     * @param entries the {@code loadOrder} entries, lowest priority first. An entry with {@code *} or {@code ?} matches every
     *                own pack name ({@link Glob}) that no plain entry names and no earlier pattern matched, in
     *                {@code own}'s order; anchors are exact ids
     * @param own     every pack found in the folder, file or folder name to pack id, iterating in the order unlisted packs load
     * @param warn    receives one message per entry that is ignored
     */
    static Placement parse(List<String> entries, Map<String, String> own, Consumer<String> warn) {
        Set<String> ownPackIds = new HashSet<>(own.values());
        Set<String> listed = new HashSet<>();
        // A plain name wins over any pattern, wherever each is listed.
        Set<String> named = new HashSet<>();
        for (String entry : entries) {
            if (!entry.startsWith(ANCHOR) && !Glob.isPattern(entry)) {
                named.add(entry);
            }
        }
        List<Group> groups = new ArrayList<>();
        List<String> pending = new ArrayList<>();
        for (String entry : entries) {
            if (entry.startsWith(ANCHOR)) {
                String anchor = entry.substring(ANCHOR.length());
                if (own.containsKey(anchor) || ownPackIds.contains(anchor)) {
                    warn.accept("anchors on " + anchor + ", which is one of its own packs; list the pack itself instead");
                } else {
                    groups.add(new Group(anchor, List.copyOf(pending)));
                    pending.clear();
                }
            } else if (Glob.isPattern(entry)) {
                boolean any = false;
                for (Map.Entry<String, String> pack : own.entrySet()) {
                    if (Glob.matches(entry, pack.getKey())) {
                        any = true;
                        if (!named.contains(pack.getKey()) && listed.add(pack.getKey())) {
                            pending.add(pack.getValue());
                        }
                    }
                }
                if (!any) {
                    warn.accept("lists " + entry + ", which matches no pack");
                }
            } else if (!own.containsKey(entry)) {
                warn.accept("lists " + entry + ", which is not a pack");
            } else if (listed.add(entry)) {
                pending.add(own.get(entry));
            }
        }
        List<String> top = new ArrayList<>();
        own.forEach((name, id) -> {
            if (!listed.contains(name)) {
                top.add(id);
            }
        });
        top.addAll(pending);
        groups.add(new Group(null, top));
        return new Placement(groups);
    }

    /** Every own pack id. */
    Set<String> ownIds() {
        return ownIds;
    }

    /**
     * Returns {@code selected} with the own packs moved to their places. Other packs keep their order.
     *
     * @param missing receives each anchor that names no selected pack; its packs join the next anchor's group
     */
    <T> List<T> apply(List<T> selected, Function<T, String> idOf, Consumer<String> missing) {
        Map<String, T> own = new HashMap<>();
        List<T> others = new ArrayList<>();
        Set<String> otherIds = new HashSet<>();
        for (T pack : selected) {
            String id = idOf.apply(pack);
            if (ownIds.contains(id)) {
                own.put(id, pack);
            } else {
                others.add(pack);
                otherIds.add(id);
            }
        }

        Map<String, List<String>> below = new HashMap<>();
        List<String> carried = new ArrayList<>();
        List<String> top = List.of();
        for (Group group : groups) {
            carried.addAll(group.ids());
            if (group.anchor() == null) {
                top = carried;
            } else if (otherIds.contains(group.anchor())) {
                below.computeIfAbsent(group.anchor(), anchor -> new ArrayList<>()).addAll(carried);
                carried = new ArrayList<>();
            } else {
                missing.accept(group.anchor());
            }
        }

        List<T> result = new ArrayList<>(selected.size());
        for (T pack : others) {
            addOwn(result, below.getOrDefault(idOf.apply(pack), List.of()), own);
            result.add(pack);
        }
        addOwn(result, top, own);
        return result;
    }

    private static <T> void addOwn(List<T> result, List<String> ids, Map<String, T> own) {
        for (String id : ids) {
            T pack = own.get(id);
            if (pack != null) {
                result.add(pack);
            }
        }
    }
}
