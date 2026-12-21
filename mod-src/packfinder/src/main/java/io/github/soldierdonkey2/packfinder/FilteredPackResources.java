package io.github.soldierdonkey2.packfinder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Set;

/** A pack without the files its {@link PackFilter} hides, so the game finds them in the packs below instead. */
final class FilteredPackResources implements PackResources {
    private final PackResources pack;
    private final PackFilter filter;

    FilteredPackResources(PackResources pack, PackFilter filter) {
        this.pack = pack;
        this.filter = filter;
    }

    @Override
    public IoSupplier<InputStream> getRootResource(String... parts) {
        return filter.hides(String.join("/", parts)) ? null : pack.getRootResource(parts);
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
        return hides(type, location) ? null : pack.getResource(type, location);
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        pack.listResources(type, namespace, path, (location, resource) -> {
            if (!hides(type, location)) {
                output.accept(location, resource);
            }
        });
    }

    private boolean hides(PackType type, ResourceLocation location) {
        return filter.hides(type.getDirectory() + "/" + location.getNamespace() + "/" + location.getPath());
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return pack.getNamespaces(type);
    }

    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> serializer) throws IOException {
        return pack.getMetadataSection(serializer);
    }

    @Override
    public String packId() {
        return pack.packId();
    }

    @Override
    public boolean isBuiltin() {
        return pack.isBuiltin();
    }

    @Override
    public boolean isHidden() {
        return pack.isHidden();
    }

    @Override
    public Collection<PackResources> getChildren() {
        return pack.getChildren();
    }

    @Override
    public void close() {
        pack.close();
    }
}
