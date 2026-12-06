/**
 *                PROJECT MAP
 * <b>LEONARDO CODEX — Root Architecture Map</b>
 *
 * <pre>
 *                     [ Main / Initializer ]  (Assembly &amp; Lifecycle)
 *                               │
 *          ┌────────────────────┼────────────────────┐
 *          ▼                    ▼                    ▼
 *     [ render ]          [ network ]            [ core ]
 *   (Window &amp; Tray)    (client + agents)     (World &amp; Engine)
 *          │                    │                    │
 *          └────────────────────┼────────────────────┘
 *                               ▼
 *                     [ config ] ──► [ util ]
 *                    (JSON &amp; IO)   (Base Tools)
 * </pre>
 *
 * <h3>Module Boundaries &amp; Dependency Rules</h3>
 * <ul>
 *   <li><b>{@code util}</b> — Independent helpers (logging, file IO, formatting). Knows nothing about other project packages.</li>
 *   <li><b>{@code config}</b> — Settings and JSON storage ({@code configs/*.json}). Depends only on {@code util}.</li>
 *   <li><b>{@code core}</b> — GURPS game state ({@code World}), character sheets, and turn engine. Depends only on {@code config} and {@code util}.</li>
 *   <li><b>{@code network}</b> — External communications split into two sub-domains:
 *     <ul>
 *       <li>{@code network.client} — Player/UI transport (Javalin HTTP, WebSocket, encryption, tokens).</li>
 *       <li>{@code network.agents} — AI providers (HTTP LLM APIs, browser CDP bridge, cooldown queues).</li>
 *     </ul>
 *     Depends on {@code core}, {@code config}, and {@code util}. Never touches {@code render}.
 *   </li>
 *   <li><b>{@code render}</b> — Native desktop host window (WebView2) and system tray. Depends only on {@code config} and {@code util}.</li>
 * </ul>
 */
package org.maven;
