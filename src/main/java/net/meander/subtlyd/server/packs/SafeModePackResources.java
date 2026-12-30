package net.meander.subtlyd.server.packs;

import net.meander.subtlyd.util.SharedConstantsSD;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

public final class SafeModePackResources implements PackResources {
    private static final Set<String> HIDDEN_DIRECTORIES = Set.of("items");
    private final PackResources delegate;

    public SafeModePackResources(PackResources delegate) {
        this.delegate = delegate;
    }

    private static boolean isHidden(PackType type, Identifier id) {
        if (type == PackType.CLIENT_RESOURCES && id.getNamespace().equals(SharedConstantsSD.NAMESPACE)) {
            return HIDDEN_DIRECTORIES.stream().anyMatch(directory -> id.getPath().startsWith(directory + "/"));
        }

        return false;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... elements) {
        return delegate.getRootResource(elements);
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier id) {
        return isHidden(type, id) ? null : delegate.getResource(type, id);
    }

    @Override
    public void listResources(PackType type, String namespace, String directory, ResourceOutput output) {
        this.delegate.listResources(type, namespace, directory, (id, supplier) -> {
            if (!isHidden(type, id)) {
                output.accept(id, supplier);
            }
        });
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return delegate.getNamespaces(type);
    }

    @Override
    public <T> @Nullable T getMetadataSection(MetadataSectionType<T> type) throws IOException {
        return delegate.getMetadataSection(type);
    }

    @Override
    public PackLocationInfo location() {
        return delegate.location();
    }

    @Override
    public void close() {
        delegate.close();
    }
}