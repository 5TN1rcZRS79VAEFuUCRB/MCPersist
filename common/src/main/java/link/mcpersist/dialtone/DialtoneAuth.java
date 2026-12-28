package link.mcpersist.dialtone;

import com.google.common.primitives.Bytes;
import link.mcpersist.DialtoneConnectionExtensions;
import net.minecraft.network.Connection;
import net.minecraft.util.crypto.SessionKeys;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public final class DialtoneAuth {
    /**
     * The login's keys, with what Mojang authentication signs tied to the Dialtone connection it
     * runs over. Dialtone connections skip the game's own encryption (see ConnectionMixin), so
     * without this someone in the middle could pass the login through between two connections of
     * their own, and then read and change everything after it. Both ends have to do the same.
     */
    public static SessionKeys bind(SessionKeys keys, Connection connection) {
        var dialtone = (DialtoneConnectionExtensions) connection;
        if (!dialtone.mcpersist$isDialtone()) {
            return keys;
        }
        SecretKey auth = keys.authSignature();
        byte[] bound = Bytes.concat(auth.getEncoded(), dialtone.mcpersist$authDigest());
        return new SessionKeys(keys.sessionCommonInfo(), keys.peerInfoA(), keys.peerInfoB(), keys.streamAToB(),
                keys.streamBToA(), new SecretKeySpec(bound, auth.getAlgorithm()), keys.integritySignature());
    }

    private DialtoneAuth() {}
}
