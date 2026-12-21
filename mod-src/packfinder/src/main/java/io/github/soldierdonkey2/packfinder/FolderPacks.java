package io.github.soldierdonkey2.packfinder;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Every pack in one folder, except those the order file excludes, as required packs placed by the order file
 * ({@link Placement}), without the files its {@code filter} hides ({@link FilteredPackResources}).
 */
public class FolderPacks implements RepositorySource {
    private final Path folder;
    private final Path orderFile;
    private final PackType type;
    private final String idPrefix;
    /** The order file as of the last {@link #loadPacks}. */
    private Placement placement = Placement.parse(List.of(), Map.of(), message -> { });
    /** Anchors last reported as unknown, so each change is logged once rather than on every rebuild. */
    private Set<String> reportedMissing = Set.of();
    /** Whether the order file asks for {@code logOrder}, as of the last {@link #loadPacks}. */
    private boolean logOrder;
    /** The selection last logged for {@code logOrder}, so an unchanged order isn't logged again. */
    private List<String> loggedOrder = List.of();

    FolderPacks(Path folder, Path orderFile, PackType type, String idPrefix) {
        this.folder = folder;
        this.orderFile = orderFile;
        this.type = type;
        this.idPrefix = idPrefix;
    }

    @Override
    public void loadPacks(Consumer<Pack> consumer) {
        OrderFile order = readOrder();
        for (String name : order.excludedButListed()) {
            PackFinder.LOGGER.warn("[PackFinder] {} lists {} in loadOrder and exclude; it stays excluded", orderFile, name);
        }
        Map<String, Pack> found = new TreeMap<>();
        List<String> skipped = new ArrayList<>();
        try {
            Files.createDirectories(folder);
            FolderRepositorySource.discoverPacks(folder, false, (path, resources) -> {
                String name = path.getFileName().toString();
                // Left to whatever else reads the folder: vanilla offers an excluded resource pack as an optional pack.
                if (order.excludes(name)) {
                    skipped.add(name);
                    return;
                }
                PackFilter filter = order.filterFor(name);
                Pack.ResourcesSupplier supplier = resources;
                if (filter != null) {
                    supplier = id -> new FilteredPackResources(resources.open(id), filter);
                    PackFinder.LOGGER.info("[PackFinder] Filtering {} with {} rules", name, filter.size());
                }
                Pack pack = Pack.readMetaAndCreate(idPrefix + name, Component.literal(name), true, supplier, type,
                        Pack.Position.TOP, PackSource.DEFAULT);
                if (pack != null) {
                    found.put(name, pack);
                } else {
                    PackFinder.LOGGER.warn("[PackFinder] Skipping unreadable pack {}", path);
                }
            });
        } catch (IOException e) {
            PackFinder.LOGGER.error("[PackFinder] Can't list {}", folder, e);
        }

        for (String entry : order.filter().keySet()) {
            if (found.keySet().stream().noneMatch(name -> Glob.matches(entry, name))) {
                PackFinder.LOGGER.warn("[PackFinder] {} filters {}, which matches no pack in {}", orderFile, entry, folder);
            }
        }

        Map<String, String> ids = new TreeMap<>();
        found.forEach((name, pack) -> ids.put(name, pack.getId()));
        List<String> entries = order.loadOrder().stream()
                .filter(entry -> entry.startsWith(Placement.ANCHOR) || Glob.isPattern(entry) || !order.excludes(entry))
                .toList();
        placement = Placement.parse(entries, ids,
                problem -> PackFinder.LOGGER.warn("[PackFinder] {} {} in {}", orderFile, problem, folder));
        reportedMissing = Set.of();
        logOrder = order.logOrder();
        loggedOrder = List.of();
        found.values().forEach(consumer);
        PackFinder.LOGGER.info("[PackFinder] Found {} packs in {}{}", found.size(), folder,
                skipped.isEmpty() ? "" : "; excluded: " + String.join(", ", skipped));
    }

    private OrderFile readOrder() {
        if (!Files.isRegularFile(orderFile)) {
            return OrderFile.EMPTY;
        }
        try (Reader reader = Files.newBufferedReader(orderFile)) {
            return OrderFile.parse(reader);
        } catch (IOException | RuntimeException e) {
            PackFinder.LOGGER.error("[PackFinder] Can't read {}; loading every pack alphabetically", orderFile, e);
            return OrderFile.EMPTY;
        }
    }

    /**
     * Moves this folder's packs to their places in the selection: below their anchors, or at the top.
     *
     * @param available ids of every pack the repository knows, selected or not
     */
    public List<Pack> reorder(List<Pack> selected, Collection<String> available) {
        Set<String> missing = new LinkedHashSet<>();
        List<Pack> result = placement.apply(selected, Pack::getId, missing::add);
        // Vanilla also rebuilds partial selections (e.g. while a world loads), so an anchor that exists but isn't
        // selected right now is normal. Only an anchor no pack has is a mistake in the order file.
        Set<String> unknown = new LinkedHashSet<>();
        for (String anchor : missing) {
            if (available.contains(anchor)) {
                PackFinder.LOGGER.debug("[PackFinder] {}: anchor {} is not selected in this rebuild", orderFile, anchor);
            } else {
                unknown.add(anchor);
            }
        }
        if (!unknown.equals(reportedMissing)) {
            reportedMissing = Set.copyOf(unknown);
            for (String anchor : unknown) {
                PackFinder.LOGGER.warn("[PackFinder] {} anchors on {}, which is not a pack; the packs listed before it"
                                + " load below the next anchor instead. Available packs: {}", orderFile, anchor,
                        String.join(", ", available.stream().filter(id -> !placement.ownIds().contains(id)).sorted()
                                .toList()));
            }
        }
        if (logOrder) {
            logSelection(result, available);
        }
        return result;
    }

    /** Logs the selection, one pack per line, lowest priority first, then the packs available but not selected. */
    private void logSelection(List<Pack> result, Collection<String> available) {
        List<String> ids = result.stream().map(Pack::getId).toList();
        if (ids.equals(loggedOrder)) {
            return;
        }
        loggedOrder = ids;
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            text.append(String.format("%n  %3d %s%s", i + 1, id, placement.ownIds().contains(id) ? "  (packfinder)" : ""));
        }
        List<String> unselected = available.stream().filter(id -> !ids.contains(id)).sorted().toList();
        PackFinder.LOGGER.info("[PackFinder] {} order, lowest priority first:{}{}", folder.getFileName(), text,
                unselected.isEmpty() ? "" : String.format("%n  available, not selected: %s", String.join(", ", unselected)));
    }
}
