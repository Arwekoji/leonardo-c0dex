package org.maven.network.client.gateway.socket;

import io.javalin.websocket.WsCloseContext;
import io.javalin.websocket.WsConnectContext;
import io.javalin.websocket.WsErrorContext;
import io.javalin.websocket.WsMessageContext;
import org.maven.config.section.Network;
import org.maven.core.state.EntityId;
import org.maven.core.state.World;
import org.maven.network.Metrics;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.access.PacketCipher;
import org.maven.network.client.format.Packet;
import org.maven.network.client.format.Session;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.exc.ValueInstantiationException;

import java.security.GeneralSecurityException;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Шлюз WebSocket-соединений: приём трафика, валидация, расшифровка и передача пакетов в ядро
 */
public class SocketGateway {
    private final SessionRegistry registry;
    private final ConnectionGuard guard;
    private final ObjectMapper mapper;
    private final World worldState;

    private volatile BiConsumer<Session, Packet.FromClient> packetListener;
    private volatile Consumer<Session> connectListener;
    private volatile Network config;

    public SocketGateway(Network config, ObjectMapper mapper, ConnectionGuard guard, World worldState) {
        if (config == null || mapper == null || guard == null || worldState == null) {
            throw new IllegalArgumentException("Отсутствуют обязательные зависимости для SocketGateway");
        }
        this.config = config;
        this.mapper = mapper;
        this.guard = guard;
        this.worldState = worldState;
        this.registry = new SessionRegistry(config, mapper, worldState);
    }

    public void setPacketListener(BiConsumer<Session, Packet.FromClient> packetListener) {
        this.packetListener = packetListener;
    }

    public void setConnectListener(Consumer<Session> connectListener) {
        this.connectListener = connectListener;
    }

    public void onConnect(WsConnectContext ctx) {
        String rawToken = guard.resolveToken(ctx.queryParam("token"));
        if (rawToken == null) {
            ctx.closeSession(config.WS_POLICY_VIOLATION, "Unauthorized");
            Metrics.incBlocked();
            return;
        }

        registry.kickDevice(rawToken);
        Session session = new Session(rawToken, config, ctx);
        registry.register(ctx.sessionId(), session);
        registry.sendPacket(session, Packet.FromServer.status(worldState.currentTurn(), EntityId.SYSTEM_CORE, registry.busyFlag()));

        Consumer<Session> onConnectCb = this.connectListener;
        if (onConnectCb != null) onConnectCb.accept(session);
    }

    public void onMessage(WsMessageContext ctx) {
        Session session = registry.get(ctx.sessionId());
        Metrics.incWsIn();

        if (session == null) {
            ctx.closeSession(config.WS_POLICY_VIOLATION, "Session not registered");
            return;
        }
        if (!session.checkSpamRate()) {
            sendError(session, "RATE_LIMIT_EXCEEDED");
            Metrics.incRateLimited();
            return;
        }

        String raw = ctx.message();
        if (raw == null || raw.length() > config.MAX_RAW_MESSAGE_LENGTH) {
            sendError(session, "PAYLOAD_TOO_LARGE");
            Metrics.incBadPacket();
            return;
        }

        String json = raw;
        if (config.encryptionEnabled()) {
            try {
                json = PacketCipher.decrypt(raw, session.getCipherKey());
            } catch (GeneralSecurityException | IllegalArgumentException e) {
                sendError(session, "DECRYPTION_FAILED");
                Metrics.incBadPacket();
                return;
            }
        }

        try {
            Packet.FromClient packet = mapper.readValue(json, Packet.FromClient.class);
            BiConsumer<Session, Packet.FromClient> listener = this.packetListener;
            if (listener != null) listener.accept(session, packet);
        } catch (ValueInstantiationException e) {
            sendError(session, e.getCause() != null ? e.getCause().getMessage() : "INVALID_JSON");
            Metrics.incBadPacket();
        } catch (JacksonException e) {
            sendError(session, "INVALID_JSON");
            Metrics.incBadPacket();
        }
    }

    public void onClose(WsCloseContext ctx) { registry.remove(ctx.sessionId()); }
    public void onError(WsErrorContext ctx) { registry.remove(ctx.sessionId()); }

    private void sendError(Session session, String reason) {
        registry.sendPacket(session, Packet.FromServer.error(worldState.currentTurn(), EntityId.SYSTEM_CORE, reason, registry.busyFlag()));
    }

    public void sendPacket(Session session, Packet.FromServer packet) { registry.sendPacket(session, packet); }
    public void broadcast(Packet.FromServer packet) { registry.broadcast(packet); }
    public void kickDevice(String token) { registry.kickDevice(token); }
    public String getTokenClientIp(String token) { return registry.getTokenClientIp(token); }
    public int getCountClients() { return registry.getCountClients(); }
    public boolean getBusy() { return registry.getBusy(); }
    public void setBusy(boolean busy) { registry.setBusy(busy); }

    public void updateConfig(Network newConfig) {
        if (newConfig != null) {
            this.config = newConfig;
            registry.updateConfig(newConfig);
        }
    }
}
