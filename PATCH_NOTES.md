# PATCH_NOTES.md — PolyPure (`offline-clean`)

Este documento detalla los cambios realizados sobre el fork de `Polyfrost/PolyPlus` para convertirlo en **PolyPure**: un mod 100% offline y privado, manteniendo intactas las funciones puramente locales y estéticas (menú principal, lobby local, pantalla de pausa, capas de Minecraft/locales, shaders, desenfoque, configuraciones locales) y evitando borrar carpetas o dependencias para facilitar futuros merges con el repositorio original.

---

## Resumen de auditoría

El proyecto ya contaba con una puerta central de privacidad (`PrivacyConsent` + `PrivacyGate`) que controla las peticiones HTTP a `*.polyfrost.org`, la autenticación (`PolyAuthorization`), el WebSocket (`PolyConnection`), la red P2P/EOS (`P2PSessionManager`), Sentry (`PolyPlusSentry` y `PolyPlusCrashLogUploader`), la telemetría de rendimiento (`PerfTelemetry`), los servidores patrocinados (`FeaturedServers`), el estado de servicio (`StatusPage`), las noticias (`NewsFeed`), la detección de mods (`BadMods`), el orden remoto de mods (`DefaultModOrder`), los eventos (`EventsRepository`) y las funciones sociales (`FriendsRepository`, `GroupsRepository`, `DiscordLink`).

Además se detectaron llamadas de red o elementos de interfaz no bloqueados por esa puerta (documentos legales, comparación de modpack con Modrinth, changelog remoto en GitHub, pantalla de tienda/Marketplace y avisos de consentimiento en el Wardrobe).

---

## Archivos modificados

1. `src/main/kotlin/org/polyfrost/polyplus/privacy/PrivacyConsent.kt`
   - `state()` devuelve siempre `State.DECLINED`.
   - `needsPrompt()` devuelve siempre `false` (no muestra el diálogo de Términos de Servicio / Privacidad).
   - `allowsOnlineServices()` devuelve siempre `false` (desactiva `PrivacyGate`, `PolyAuthorization`, `PolyConnection`, `P2PSessionManager`, `PolyPlusSentry`, `PolyPlusCrashLogUploader`, `PerfTelemetry`, `FeaturedServers`, `StatusPage`, `NewsFeed`, `BadMods`, `DefaultModOrder.refresh()`, etc.).
   - `accept(...)` convertido en no-op para impedir reactivar servicios en línea.

2. `src/main/kotlin/org/polyfrost/polyplus/client/legal/LegalDocuments.kt`
   - `load()` ya no realiza peticiones HTTP a `https://data-v2.polyfrost.org/oneclient/tos.json`; devuelve el caché local si existe o un `Result.failure(...)` seguro.

3. `src/main/kotlin/org/polyfrost/polyplus/client/features/ModpackDiff.kt`
   - `logAsync()` retorna inmediatamente al inicio para evitar consultar `https://api.modrinth.com/v2` al iniciar el juego.

4. `src/main/kotlin/org/polyfrost/polyplus/client/gui/ModpackChangelog.kt`
   - `load()` retorna `CompletableFuture.completedFuture("")` sin descargar `MODPACK_CHANGELOG.md` desde `raw.githubusercontent.com`.

5. `src/main/kotlin/org/polyfrost/polyplus/client/cosmetics/CosmeticCatalog.kt`
   - Añadido retorno temprano si `!PrivacyConsent.allowsOnlineServices()` en `refreshCatalog()` y `refreshPlayer()`, evitando cualquier descarga del catálogo o cosméticos remotos del jugador.

6. `src/main/kotlin/org/polyfrost/polyplus/client/gui/lobbyshell/LobbyShell.kt`
   - En `LobbyPage.hidden`, las pestañas `Marketplace`, `Social`, `News` y `Events` devuelven siempre `true`, ocultando tienda/Marketplace, social, noticias y eventos del lobby. `Wardrobe` permanece accesible para funciones locales (capas de Minecraft).

7. `src/main/kotlin/org/polyfrost/polyplus/client/gui/menuwardrobe/MenuWardrobePage.kt`
   - `consentCard` inicializado en `false` para no mostrar la tarjeta de consentimiento online al abrir el Wardrobe.

8. `src/main/kotlin/org/polyfrost/polyplus/client/gui/menuwardrobe/MenuWardrobePanels.kt`
   - En `CapesOnlyPanel`, actualizado el texto a modo offline y eliminado el botón `"Turn on online services"`.

9. `src/main/kotlin/org/polyfrost/polyplus/client/social/SocialOverlay.kt`
   - Añadido retorno temprano en `toggle()` y `open()` cuando `!PrivacyConsent.allowsOnlineServices()` para que el atajo de teclado tampoco abra la interfaz social.

10. `src/main/kotlin/org/polyfrost/polyplus/client/PolyPlusConfig.kt`
    - Valores por defecto cambiados a `false` para `performanceTelemetry`, `badModWarnings` y `acceptedLegalTerms`.
    - Ocultadas en la interfaz de configuración las opciones `acceptedLegalTerms`, `performanceTelemetry`, `badModWarnings` y `socialsMenuKeybind`.
