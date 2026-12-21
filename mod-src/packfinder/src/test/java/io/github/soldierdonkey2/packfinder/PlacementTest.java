package io.github.soldierdonkey2.packfinder;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlacementTest {
    /** Own packs a, b, c, d (ids equal names), found in the folder. */
    private static Map<String, String> own(String... names) {
        Map<String, String> found = new TreeMap<>();
        for (String name : names) {
            found.put(name, name);
        }
        return found;
    }

    private static List<String> arrange(List<String> entries, Map<String, String> own, List<String> selected,
                                        List<String> warnings, List<String> missing) {
        Placement placement = Placement.parse(entries, own, warnings::add);
        return placement.apply(selected, Function.identity(), missing::add);
    }

    private static List<String> arrange(List<String> entries, Map<String, String> own, List<String> selected) {
        List<String> warnings = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<String> result = arrange(entries, own, selected, warnings, missing);
        assertEquals(List.of(), warnings, "warnings");
        assertEquals(List.of(), missing, "missing anchors");
        return result;
    }

    @Test
    void withoutAnchorsOwnPacksGoOnTopUnlistedFirst() {
        // 1.0 behaviour: unlisted alphabetically, then listed in order, all above the other packs.
        assertEquals(List.of("vanilla", "mod:x", "b", "d", "c", "a"),
                arrange(List.of("c", "a"), own("a", "b", "c", "d"), List.of("vanilla", "b", "mod:x", "a", "c", "d")));
    }

    @Test
    void anchoredPacksLoadDirectlyBelowTheirAnchor() {
        assertEquals(List.of("vanilla", "a", "mod:x", "b", "c", "mod:y", "d"),
                arrange(List.of("a", "@mod:x", "b", "c", "@mod:y", "d"), own("a", "b", "c", "d"),
                        List.of("d", "c", "vanilla", "b", "mod:x", "a", "mod:y")));
    }

    @Test
    void unlistedPacksJoinTheTopGroupBelowTheListedOnes() {
        assertEquals(List.of("a", "mod:x", "c", "b"),
                arrange(List.of("a", "@mod:x", "b"), own("a", "b", "c"), List.of("mod:x", "a", "b", "c")));
    }

    @Test
    void anchorOnTheBottomPackPutsPacksBelowEverything() {
        assertEquals(List.of("a", "vanilla", "mod:x"),
                arrange(List.of("a", "@vanilla"), own("a"), List.of("vanilla", "mod:x", "a")));
    }

    @Test
    void missingAnchorMovesItsPacksToTheNextGroup() {
        List<String> warnings = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        assertEquals(List.of("vanilla", "a", "b", "mod:y", "c"),
                arrange(List.of("a", "@mod:gone", "b", "@mod:y", "c"), own("a", "b", "c"),
                        List.of("vanilla", "mod:y", "a", "b", "c"), warnings, missing));
        assertEquals(List.of(), warnings);
        assertEquals(List.of("mod:gone"), missing);
    }

    @Test
    void missingLastAnchorMovesItsPacksToTheTop() {
        List<String> missing = new ArrayList<>();
        assertEquals(List.of("vanilla", "a", "b"),
                arrange(List.of("a", "@mod:gone", "b"), own("a", "b"), List.of("a", "vanilla", "b"), new ArrayList<>(),
                        missing));
        assertEquals(List.of("mod:gone"), missing);
    }

    @Test
    void anchorOnAnOwnPackIsIgnoredWithAWarning() {
        List<String> warnings = new ArrayList<>();
        assertEquals(List.of("mod:x", "a", "b"),
                arrange(List.of("a", "@b", "b"), own("a", "b"), List.of("b", "mod:x", "a"), warnings,
                        new ArrayList<>()));
        assertEquals(1, warnings.size(), warnings.toString());
    }

    @Test
    void ownPackIdsAreCaughtAsAnchorsToo() {
        // Resource packs have the id "file/<name>"; the entry is the name, and an anchor on the id is an own pack.
        Map<String, String> found = new TreeMap<>(Map.of("a.zip", "file/a.zip"));
        List<String> warnings = new ArrayList<>();
        assertEquals(List.of("vanilla", "file/a.zip", "fabric"),
                arrange(List.of("a.zip", "@fabric", "@file/a.zip"), found, List.of("vanilla", "fabric", "file/a.zip"),
                        warnings, new ArrayList<>()));
        assertEquals(1, warnings.size(), warnings.toString());
    }

    @Test
    void unknownEntriesAndDuplicatesAreSkipped() {
        List<String> warnings = new ArrayList<>();
        assertEquals(List.of("mod:x", "a", "b"),
                arrange(List.of("gone.zip", "a", "a", "b"), own("a", "b"), List.of("b", "a", "mod:x"), warnings,
                        new ArrayList<>()));
        assertEquals(1, warnings.size(), warnings.toString());
    }

    @Test
    void sameAnchorTwiceKeepsListedOrder() {
        assertEquals(List.of("a", "b", "mod:x"),
                arrange(List.of("a", "@mod:x", "b", "@mod:x"), own("a", "b"), List.of("mod:x", "b", "a")));
    }

    @Test
    void patternListsTheOtherMatchingPacksAlphabeticallyAtItsPlace() {
        // ex_b and ex_a are named, so the pattern only takes ex_c.
        assertEquals(List.of("vanilla", "ex_b", "ex_c", "fabric", "a", "ex_a"),
                arrange(List.of("ex_b", "ex_*", "@fabric", "ex_a"), own("a", "ex_a", "ex_b", "ex_c"),
                        List.of("ex_a", "vanilla", "a", "ex_b", "fabric", "ex_c")));
    }

    @Test
    void patternMatchingNothingWarns() {
        List<String> warnings = new ArrayList<>();
        arrange(List.of("zz_*"), own("a"), List.of("a"), warnings, new ArrayList<>());
        assertEquals(1, warnings.size(), warnings.toString());
    }

    @Test
    void earlierPatternsWinOverLaterOnes() {
        assertEquals(List.of("ex_a", "ex_b", "mod:x", "a"),
                arrange(List.of("ex_*", "@mod:x", "*"), own("a", "ex_a", "ex_b"), List.of("a", "mod:x", "ex_b", "ex_a")));
    }
}
