package net.meander.subtlyd.resources;

import net.meander.subtlyd.util.UtilSD;
import net.minecraft.resources.Identifier;

public class IdentifierSD {
    public static Identifier identifier(String string) {
        return Identifier.fromNamespaceAndPath(UtilSD.NAMESPACE, string);
    }
}
