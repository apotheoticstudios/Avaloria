package io.github.soldierdonkey2.packfinder;

import java.util.regex.Pattern;

/**
 * Wildcards for paths inside a pack, as used by {@code filter}: {@code *} is any run of characters within one folder,
 * {@code ?} one such character, {@code **} any run including {@code /}, and {@code **}{@code /} any number of folders,
 * none included.
 */
final class PathGlob {
    private PathGlob() {
    }

    /** The case-sensitive regex for a whole path. */
    static Pattern compile(String glob) {
        StringBuilder regex = new StringBuilder();
        for (int i = 0; i < glob.length(); i++) {
            char c = glob.charAt(i);
            if (c == '*' && glob.startsWith("**/", i)) {
                regex.append("(?:.*/)?");
                i += 2;
            } else if (c == '*' && glob.startsWith("**", i)) {
                regex.append(".*");
                i++;
            } else if (c == '*') {
                regex.append("[^/]*");
            } else if (c == '?') {
                regex.append("[^/]");
            } else {
                regex.append(Pattern.quote(String.valueOf(c)));
            }
        }
        return Pattern.compile(regex.toString(), Pattern.DOTALL);
    }
}
