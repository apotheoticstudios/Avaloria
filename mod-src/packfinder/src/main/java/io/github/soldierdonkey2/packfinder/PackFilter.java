package io.github.soldierdonkey2.packfinder;

import java.util.List;
import java.util.regex.Pattern;

/** The files one pack hides: the {@code filter} rules that apply to it, matched against paths from the pack's root. */
final class PackFilter {
    private final List<Pattern> patterns;

    PackFilter(List<String> globs) {
        this.patterns = globs.stream().map(PathGlob::compile).toList();
    }

    /** Whether the pack should act as if it didn't have {@code path}. {@code pack.mcmeta} is never hidden. */
    boolean hides(String path) {
        if (path.equals("pack.mcmeta")) {
            return false;
        }
        for (Pattern pattern : patterns) {
            if (pattern.matcher(path).matches()) {
                return true;
            }
        }
        return false;
    }

    /** How many rules there are. */
    int size() {
        return patterns.size();
    }
}
