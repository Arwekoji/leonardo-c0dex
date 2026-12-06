package org.maven.network.client.gateway.socket;

import org.maven.config.section.Network;
import org.maven.core.state.EntityId;
import org.maven.core.state.World;
import org.maven.network.Metrics;
import org.maven.network.client.access.PacketCipher;
import org.maven.network.client.format.Packet;
import org.maven.network.client.format.Session;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.security.GeneralSecurityException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Реестр активных WebSocket-сессий, рассылка пакетов и статус занятости сервера
 */
public class SessionRegistry {
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper mapper;
    private final World worldState;
    private final AtomicBoolean isBusy = new AtomicBoolean(false);
    private volatile Network config;

    public SessionRegistry(Network config, ObjectMapper mapper, World worldState) {
        this.config = config;
        this.mapper = mapper;
        this.worldState = worldState;
    }

    public void register(String sessionId, Session session) {
        sessions.put(sessionId, session);
    }

    public Session get(String sessionId) {
        return sessions.get(sessionId);
    }

    public void remove(String sessionId) {
        sessions.remove(sessionId);
    }

    public void sendPacket(Session session, Packet.FromServer packet) {
        if (session == null || packet == null) return;
        try {
            String payload = mapper.writeValueAsString(packet);
            if (config.encryptionEnabled()) {
                payload = PacketCipher.encrypt(payload, session.getCipherKey());
            }
            session.send(payload);
            Metrics.incWsOut();
        } catch (JacksonException | GeneralSecurityException ignored) {
        }
    }

    public void broadcast(Packet.FromServer packet) {
        if (packet == null || sessions.isEmpty()) return;
        try {
            String json = mapper.writeValueAsString(packet);
            for (Session session : sessions.values()) {
                String payload = config.encryptionEnabled()
                        ? PacketCipher.encrypt(json, session.getCipherKey()) : json;
                session.send(payload);
                Metrics.incWsOut();
            }
        } catch (JacksonException | GeneralSecurityException ignored) {
        }
    }

    public void kickDevice(String deviceToken) {
        if (deviceToken == null || deviceToken.isBlank()) return;
        sessions.entrySet().removeIf(entry -> {
            Session s = entry.getValue();
            if (deviceToken.equals(s.getDeviceToken())) {
                s.disconnect();
                return true;
            }
            return false;
        });
    }

    public String getTokenClientIp(String token) {
        if (token == null || token.isBlank()) return null;
        for (Session s : sessions.values()) {
            if (token.equals(s.getDeviceToken())) {
                return s.getClientIp() != null ? s.getClientIp() : "Online";
            }
        }
        return null;
    }

    public int getCountClients() {
        return sessions.size();
    }

    public boolean getBusy() {
        return isBusy.get();
    }

    public AtomicBoolean busyFlag() {
        return isBusy;
    }

    public void setBusy(boolean busyStatus) {
        if (isBusy.getAndSet(busyStatus) != busyStatus) {
            broadcast(Packet.FromServer.status(worldState.currentTurn(), EntityId.SYSTEM_CORE, isBusy));
        }
    }

    public void updateConfig(Network newConfig) {
        if (newConfig != null) this.config = newConfig;
    }
}
