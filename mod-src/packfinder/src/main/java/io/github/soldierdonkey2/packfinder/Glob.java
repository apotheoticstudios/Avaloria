package io.github.soldierdonkey2.packfinder;

import java.util.regex.Pattern;

/** File-name wildcards for order files: {@code *} is any run of characters, {@code ?} one character. */
final class Glob {
    private Glob() {
    }

    static boolean isPattern(String entry) {
        return entry.indexOf('*') >= 0 || entry.indexOf('?') >= 0;
    }

    /** Whether {@code name} matches {@code entry}, which is a plain name or a wildcard pattern. Case-sensitive. */
    static boolean matches(String entry, String name) {
        return isPattern(entry) ? toRegex(entry).matcher(name).matches() : entry.equals(name);
    }

    static Pattern toRegex(String pattern) {
        StringBuilder regex = new StringBuilder();
        StringBuilder literal = new StringBuilder();
        for (char c : pattern.toCharArray()) {
            if (c == '*' || c == '?') {
                if (!literal.isEmpty()) {
                    regex.append(Pattern.quote(literal.toString()));
                    literal.setLength(0);
                }
                regex.append(c == '*' ? ".*" : ".");
            } else {
                literal.append(c);
            }
        }
        if (!literal.isEmpty()) {
            regex.append(Pattern.quote(literal.toString()));
        }
        return Pattern.compile(regex.toString(), Pattern.DOTALL);
    }
}
