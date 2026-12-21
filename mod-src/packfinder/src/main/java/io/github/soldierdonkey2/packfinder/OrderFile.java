package io.github.soldierdonkey2.packfinder;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One order file ({@code config/packfinder/*_order.json}): {@code loadOrder}, the entries {@link Placement} reads,
 * {@code exclude}, file or folder names (or {@link Glob} patterns) packfinder leaves alone, {@code logOrder}, whether to
 * log the resulting order, and {@code filter}, pack names (or {@link Glob} patterns) to the {@link PathGlob} paths hidden
 * from those packs. All keys are optional.
 */
record OrderFile(List<String> loadOrder, Set<String> exclude, boolean logOrder, Map<String, List<String>> filter) {
    static final OrderFile EMPTY = new OrderFile(List.of(), Set.of(), false, Map.of());

    OrderFile {
        loadOrder = List.copyOf(loadOrder);
        exclude = Set.copyOf(exclude);
        filter = Map.copyOf(filter);
    }

    /**
     * Parses an order file.
     *
     * @throws RuntimeException if the file isn't a JSON object, or a key has the wrong type
     */
    static OrderFile parse(Reader reader) {
        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
        boolean log = json.has("logOrder") && json.getAsJsonPrimitive("logOrder").getAsBoolean();
        Map<String, List<String>> filter = new LinkedHashMap<>();
        if (json.has("filter")) {
            JsonObject rules = json.getAsJsonObject("filter");
            for (String name : rules.keySet()) {
                filter.put(name, strings(rules, name));
            }
        }
        return new OrderFile(strings(json, "loadOrder"), new LinkedHashSet<>(strings(json, "exclude")), log, filter);
    }

    private static List<String> strings(JsonObject json, String key) {
        if (!json.has(key)) {
            return List.of();
        }
        JsonArray array = json.getAsJsonArray(key);
        List<String> values = new ArrayList<>(array.size());
        for (JsonElement value : array) {
            values.add(value.getAsString());
        }
        return values;
    }

    /** Whether {@code name} matches an {@code exclude} entry. */
    boolean excludes(String name) {
        for (String entry : exclude) {
            if (Glob.matches(entry, name)) {
                return true;
            }
        }
        return false;
    }

    /** The rules of every {@code filter} entry matching {@code name}, or null if there are none. */
    PackFilter filterFor(String name) {
        List<String> globs = filter.entrySet().stream()
                .filter(entry -> Glob.matches(entry.getKey(), name))
                .flatMap(entry -> entry.getValue().stream())
                .toList();
        return globs.isEmpty() ? null : new PackFilter(globs);
    }

    /** The plain {@code loadOrder} names that {@code exclude} matches; they stay excluded. */
    List<String> excludedButListed() {
        return loadOrder.stream().filter(entry -> !entry.startsWith(Placement.ANCHOR) && !Glob.isPattern(entry))
                .filter(this::excludes).distinct().toList();
    }
}
