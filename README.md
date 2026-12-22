# PolyPure

PolyPure is an offline-focused fork of [PolyPlus](https://modrinth.com/mod/polyplus) (the companion mod for OneClient). It removes everything that connects to OneClient's online servers, along with cosmetics, the marketplace, and online multiplayer features, while keeping the full menu experience and local functionality intact.

### What's Removed
- **OneClient online connections:** No telemetry, account syncing, friends list, direct messages, group chats, parties, or voice chat.
- **Cosmetics & Marketplace:** All online cosmetics, emotes, pets, badges, and the marketplace are stripped out.
- **Online world hosting:** PolyPlus's custom online hosting is removed. Regular Minecraft **Open to LAN** is kept intact, so you can easily host worlds for friends using **[e4mc](https://modrinth.com/mod/e4mc)** or similar LAN-tunneling mods.
- **Terms of Service prompts:** Since no online services are used, there are no online privacy/ToS consent popups.

### What's Kept

#### The lobby
The main menu is a live 3D lobby made from places you've played. While you play, PolyPure saves scenes from your worlds and servers, and the lobby rebuilds one behind the menu and puts your player in it.

- Pages for multiplayer, singleplayer, your local Minecraft capes (wardrobe), stats, and replays
- Browse and watch your Replay Mod or Flashback recordings from the Replays page
- Pick how the scene reveals itself, what time of day it shows, and which music plays
- Save the spot you're standing on as a scene, rename scenes, and pin the one you like most
- Switch to the classic main menu (Quickplay, featured servers, and a player preview) or back to vanilla

#### Pause screen
The pause screen shows your player next to the menu and has shortcuts to your wardrobe (local capes), replay recording, and standard **Open to LAN** (compatible with e4mc). There's a compact style too, or you can keep the vanilla one with PolyPure's buttons beside it.

#### Chat emoji
Type a shortcode like `:sob:` and it turns into an emoji. You get suggestions while you type, and there's a picker next to the chat box.

#### Extras
- A first launch setup screen for toggle sprint, motion blur, GUI scale, and other mods
- A branded loading screen
- A warning when your memory allocation is hurting performance
- A raw input switch in the controls screen (1.8.9)
- Spanish (`es_es`) localization support

## Compatibility

Like PolyPlus, PolyPure doesn't work together with Auto Reauth or with wWaypoints older than 0.9.0.

## Supported versions

- Minecraft 26.4 on Fabric.

PolyPure needs [OneConfig](https://modrinth.com/mod/oneconfig), the Compose Multiplatform mod, and Fabric Language Kotlin. The Fabric builds also need Fabric API.

## Credits
Based on [PolyPlus](https://github.com/Polyfrost/PolyPlus) by Polyfrost.
