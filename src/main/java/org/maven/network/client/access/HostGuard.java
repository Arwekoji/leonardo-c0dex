package org.maven.network.client.access;

import io.javalin.http.Context;

import java.net.InetAddress;

/**
 * Проверка прав доступа локального хоста для административных REST-запросов
 */
public final class HostGuard {
    private HostGuard() {
    }

    public static boolean isLocalRequest(String remoteIp) {
        if (remoteIp == null || remoteIp.isBlank()) return false;
        try {
            String clean = remoteIp.replace("[", "").replace("]", "").split("%")[0];
            return InetAddress.getByName(clean).isLoopbackAddress();
        } catch (Exception e) {
            return "localhost".equalsIgnoreCase(remoteIp);
        }
    }

    public static boolean isAuthorized(Context ctx, ConnectionGuard guard) {
        if (!isLocalRequest(ctx.ip())) return false;
        String authToken = ctx.header("X-Auth-Token");
        if (authToken == null || authToken.isBlank()) return false;
        return guard.getTrustedTokensSnapshot().contains(authToken.trim());
    }
}
