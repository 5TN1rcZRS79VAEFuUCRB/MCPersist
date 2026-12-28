package link.mcpersist.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import link.mcpersist.Config;
import link.mcpersist.DialtoneConnectionExtensions;
import link.mcpersist.ModCheck;
import link.mcpersist.dialtone.DialtoneAuth;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import net.minecraft.util.crypto.SessionKeys;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLoginPacketListenerImpl.class)
public class ServerLoginPacketListenerImplMixin {
    @Shadow @Final
    Connection connection;

    @Shadow
    public void disconnect(Component reason) {}

    @Unique
    private volatile boolean mcpersist$asked;
    @Unique
    private volatile boolean mcpersist$answered;

    /**
     * Asks whether the player's client has MCPersist: with requireMod, to turn away players
     * without it; otherwise only through the relay, to suggest it to them once they're in.
     * Holds the authenticated player at the last login step, which the game retries every
     * tick, until the answer comes. A client that never answers runs into the game's own 30 s
     * login timeout.
     */
    @Inject(method = "verifyLoginAndFinishConnectionSetup", at = @At("HEAD"), cancellable = true)
    private void mcpersist$askForMod(GameProfile profile, CallbackInfo ci) {
        if (mcpersist$answered || !(Config.requireMod
                || Config.dialtoneHostEnabled && ((DialtoneConnectionExtensions) connection).mcpersist$isRelayed())) {
            return;
        }
        ci.cancel();
        if (!mcpersist$asked) {
            mcpersist$asked = true;
            connection.send(new ClientboundCustomQueryPacket(ModCheck.TRANSACTION, ModCheck.QUERY));
        }
    }

    @Inject(method = "handleCustomQueryPacket", at = @At("HEAD"), cancellable = true)
    private void mcpersist$modAnswer(ServerboundCustomQueryAnswerPacket packet, CallbackInfo ci) {
        if (!mcpersist$asked || packet.transactionId() != ModCheck.TRANSACTION) {
            return;
        }
        ci.cancel();
        if (packet.payload() == null) {
            if (Config.requireMod) {
                disconnect(ModCheck.REFUSED);
                return;
            }
            ((DialtoneConnectionExtensions) connection).mcpersist$markWithoutMod();
        }
        mcpersist$answered = true;
    }

    @ModifyExpressionValue(method = "handleKey", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/crypto/SessionKeyExchange;createSessionKeys(Lnet/minecraft/util/crypto/PublicPeerInfo;)Lnet/minecraft/util/crypto/SessionKeys;"))
    private SessionKeys mcpersist$bindAuthToDialtone(SessionKeys keys) {
        return DialtoneAuth.bind(keys, connection);
    }
}
