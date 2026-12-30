package net.meander.subtlyd.resources;

import net.meander.subtlyd.util.SharedConstantsSD;
import net.minecraft.resources.Identifier;

import java.util.function.Predicate;

public class IdentifierSD {
    public static Identifier identifier(String string) {
        return Identifier.fromNamespaceAndPath(SharedConstantsSD.NAMESPACE, string);
    }

    public static Identifier commandFallback(Identifier id, Predicate<Identifier> exists) {
        Identifier sdId = identifier(id.getPath());
        boolean shouldUseSDNamespace = id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) && !exists.test(id) && exists.test(sdId);

        return shouldUseSDNamespace ? sdId : id;
    }
}
