package link.mcpersist.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import link.mcpersist.ModCheck;
import link.mcpersist.dialtone.DialtoneAuth;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.util.crypto.SessionKeys;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientHandshakePacketListenerImpl.class)
public class ClientHandshakePacketListenerImplMixin {
    @Shadow @Final private Connection connection;

    /** Tells a server with requireMod that this client has MCPersist. */
    @Inject(method = "handleCustomQuery", at = @At("HEAD"), cancellable = true)
    private void mcpersist$answerModCheck(ClientboundCustomQueryPacket packet, CallbackInfo ci) {
        if (packet.payload().id().equals(ModCheck.ID)) {
            ci.cancel();
            connection.send(new ServerboundCustomQueryAnswerPacket(packet.transactionId(), ModCheck.ANSWER));
        }
    }

    @ModifyExpressionValue(method = "handleKey", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/crypto/SessionKeyExchange;createSessionKeys(Lnet/minecraft/util/crypto/PublicPeerInfo;)Lnet/minecraft/util/crypto/SessionKeys;"))
    private SessionKeys mcpersist$bindAuthToDialtone(SessionKeys keys) {
        return DialtoneAuth.bind(keys, connection);
    }
}
