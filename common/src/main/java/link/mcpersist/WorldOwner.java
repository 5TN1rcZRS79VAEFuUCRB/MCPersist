package link.mcpersist;

import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;

/**
 * The permission the owner of an open singleplayer world has, with cheats or without. Commands
 * can only be limited by permissions, not by who runs them; see ServerPlayerMixin.
 */
public final class WorldOwner {
    public static final Permission PERMISSION =
            Permission.Atom.create(Identifier.fromNamespaceAndPath(MCPersist.MOD_ID, "world_owner"));
    public static final PermissionSet PERMISSIONS = PERMISSION::equals;

    /** Passes for the world's owner, and for whoever passes the other check. */
    public record Or(PermissionCheck other) implements PermissionCheck {
        @Override
        public boolean check(PermissionSet source) {
            return source.hasPermission(PERMISSION) || other.check(source);
        }

        // Only the game's data generator writes checks out, and it doesn't run with mods.
        @Override
        public MapCodec<? extends PermissionCheck> codec() {
            return MapCodec.unit(this);
        }
    }

    private WorldOwner() {}
}
