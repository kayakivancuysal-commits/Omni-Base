# OmniBase (Paper 1.21.11)

Oyun içi kontrol panelli, modüler all-in-one Paper eklentisi.

## Derleme
Gereken: JDK 21 ve Maven.

    mvn package

Çıktı: `target/OmniBase-0.4.0.jar` -> sunucunun `plugins/` klasörüne at, yeniden başlat.

## Kullanım
- `/omnibase` (veya `/ob`): kontrol paneli (yetki: `omnibase.admin`)
- Her modülün açma/kapama düğmesi panelde. Durum `modules.yml`'de saklanır.
- Ayarlar `config.yml` içinde.

## Yeni modül eklemek
1. `modules/` altına `Module`'den türeyen bir sınıf yaz (komut gerekiyorsa `CommandHandler` da uygula).
2. `OmniBasePlugin.onEnable()` içinde `modules.register(new YeniModulun(this));` ekle.
3. Komut gerekiyorsa `plugin.yml`'e ve `OmniBasePlugin` komut listesine ekle.
Panelde otomatik görünür.

## Modüller (76)
- **Oyuncular:** homes, death-chest, nicknames, teams, welcome, teleports (tpa/back/spawn/rtp/warp), tab-list, ranks (/rank)
- **Combat:** combat-log, pearl-cooldown, damage-limit, head-drops, bots (/bot spawn ... player = Mannequin botu)
- **Eşyalar:** banned-items, item-limits, enchant-limits, one-time-crafts
- **Dünya:** vein-miner, creeper-no-grief, worldedit (/we), pregen
- **Yetkili:** vanish, announcements, punishments, freeze, block-log, staff-tools, anticheat-lite
- **Kit & Kurallar:** kits, rules (/rules)
- **Optimizer:** lag-monitor (/lag), item-clear, mob-limiter, hopper-limiter, redstone-limiter
- **SMP:** unstable-smp (/unstable give orbital|nullhorn|nuke), lifesteal (/hearts), death-ban, border-shrink

Bazı modüller varsayılan olarak kapalıdır; panelden aç.

## Ayar sayfaları
Panelde bir modüle **sağ tıkla**: sayısal ayarlar +/- düğmeleriyle değişir (shift = x10). Değişiklikler config.yml'e yazılır (yorum satırları silinir).

## Yeni (0.5.0)
- Combat: elytra-rules, weapon-cooldowns, killstreak
- Eşyalar: recipe-blocker, custom-recipes
- Dünya: tree-capitator, auto-replant, sleep-vote, spawn-protection
- Oyuncular: afk, death-messages, chat-filter, skin, backpack (/backpack), stats, near
- Yetkili: staff-mode, warns
- Optimizer: entity-cleaner
- Kit: first-join-kit

Kurulum için KURULUM.md dosyasına bak.

## Yeni (0.6.0)
- Combat: respawn-protection, combat-restrictions
- Dünya: weather-control, no-mob-grief, no-fire-spread
- Oyuncular: messages (/msg /r /ignore), info-commands (/ping /seen)
- Yetkili: staff-chat (/sc /broadcast /clearchat), command-spy (/cspy)
- Kit: daily-reward (/daily)
- Optimizer: auto-restart

## Yeni (0.7.0) - Bot motoru
- Ortak BotManager: Mannequin botları yürür, zıplar, vurur, canı düşünce pot içer (iyileşir)
- war-horn: /warhorn give, sağ tık = yardımcı bot takımı çağırır
- bot-duel: /duel bot [1-3] 1v1 antrenman
- bot-waves: /waves start artan dalgalar, ödül
- bots: /bot spawn player|pro (pot içen botlar)
- totem-pop, kill-effects, staff-utils (/fly /gmc /gms /gma /gmsp /repair)
