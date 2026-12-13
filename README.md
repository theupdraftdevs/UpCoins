# UpCoins

[![Build](https://github.com/theupdraftdevs/UpCoins/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/theupdraftdevs/UpCoins/actions/workflows/build.yml)

Server-wide currency and cosmetic collection for the Updraft network. Players earn **UpCoins** by
playing, keeping login streaks and winning events, then spend them on permanent visual effects.

Works on **Paper / Purpur** (install the matching jar on every backend) and shares player data
through one MySQL database. No proxy-side installation is required.

## Builds

| Jar | For |
|---|---|
| `UpCoins-1.21.11.jar` | Minecraft 1.21.11 (Java 21) |
| `UpCoins-1.21.4.jar` | Minecraft 1.21.4 (Java 21) |
| `UpCoins-26.3.jar` | Minecraft 26.3 (Java 25) |

```sh
mvn clean package -P1.21.11
mvn package -P1.21.4
mvn package -P26.3
```

## Commands

| Command | Permission | Description |
|---|---|---|
| `/upcoins` | `upcoins.balance` | Show your balance |
| `/upcoins balance <player>` | `upcoins.balance.others` | Check a player's balance |
| `/upcoins give <player> <amount>` | `upcoins.give` | Add coins |
| `/upcoins set <player> <amount>` | `upcoins.set` | Set a balance |
| `/upcoins take <player> <amount>` | `upcoins.take` | Remove coins |
| `/upcoins event <player> [amount]` | `upcoins.event` | Pay an event winner |
| `/upcoins reload` | `upcoins.reload` | Reload configuration |
| `/cosmetics` | everyone | Browse owned and purchasable effects |
| `/cosmetics <name>` | everyone | Buy or toggle an effect |

Aliases: `/uc`, `/coins` for UpCoins and `/cosmetic` for cosmetics.

## Cosmetic collection

Every purchase is permanent. Once an effect is owned, toggling it on or off is free.
Effects are made from particles, so no resource pack is required.

| Cosmetic | Default price | Effect |
|---|---:|---|
| Fire Trail | 100 | Flames and smoke while moving |
| Starlight Wings | 250 | Sparkling particle wings |
| Frost Trail | 350 | Snowflake trail |
| Heart Aura | 450 | Hearts orbit the player |
| Fairy Dust | 550 | Magical sparkling orbit |
| Floating Flame | 700 | A little animated flame floats beside you |
| Melody | 750 | Musical notes orbit you |
| Cherry Blossom | 850 | Cherry petals and sparkles |
| Emerald Aura | 1,000 | Green villager-magic orbit |
| Rift Trail | 1,200 | Ender portal trail |
| Ender Aura | 1,400 | Purple portal particles orbit you |
| Soul Orbit | 1,600 | Soul-fire particles circle you |
| Divine Halo | 1,900 | A rotating halo above your head |
| Totem Spirit | 2,200 | Totem particles orbit you |
| Storm Aura | 2,600 | Electric sparks and critical-hit flashes |
| Dragon Aura | 3,200 | Dragon breath and soul fire |
| Phoenix Wings | 3,800 | Animated flame wings |
| Celestial Wings | 4,500 | Bright angelic wings |
| Abyss Wings | 5,500 | Dark soul-fire wings |
| Cosmic Wings | 7,500 | Rare portal-and-starlight wings |

Prices can be changed under `cosmetics.<id>.price` in `config.yml`.

## Cross-server ownership safety

MySQL purchases use a conditional database update that checks the current balance and ownership
before charging and appending a cosmetic. This prevents two backends from purchasing the same
cosmetic simultaneously and prevents a stale backend save from deleting cosmetics bought on
another server. Ordinary balance saves deliberately do not overwrite the cosmetics column.

Use the same MySQL database and credentials on every backend. Flatfile mode is intended for a
single server only.

## Earning UpCoins

* **Playtime** – `rewards.playtime.amount` every `interval-minutes` while online.
* **Join streaks** – `rewards.streak.base` + `rewards.streak.per-day` per consecutive day, capped
  at `rewards.streak.max`.
* **Events** – `/upcoins event <player> [amount]` (default pays `rewards.event.amount`).

## Perks

* **Extra homes** – grants the configured FoxHomes permission above the balance threshold.
* **Coin Collector tag** – adds the configured LuckPerms group above its balance threshold.
* Both require LuckPerms and update when balances change.

## Storage

```yaml
storage:
  type: mysql
  mysql:
    host: 127.0.0.1
    port: 3306
    database: upcoins
    user: upcoins
    password: ""
```

The `upcoins_players` table is created automatically. Existing installations are upgraded
automatically to a TEXT cosmetics column so the expanded collection is not constrained by the
old short VARCHAR field.
