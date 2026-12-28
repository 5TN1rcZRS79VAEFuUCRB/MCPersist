package link.mcpersist.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import link.mcpersist.WorldOwner;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @ModifyReturnValue(method = "permissions", at = @At("RETURN"))
    private PermissionSet mcpersist$addWorldOwner(PermissionSet permissions) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        return player.level().getServer().isSingleplayerOwner(player.nameAndId())
                ? permissions.union(WorldOwner.PERMISSIONS)
                : permissions;
    }
}
