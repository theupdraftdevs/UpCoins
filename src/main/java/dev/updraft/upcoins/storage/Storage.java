package dev.updraft.upcoins.storage;

import dev.updraft.upcoins.model.PlayerData;

import java.util.UUID;

public interface Storage {

    String name();

    PlayerData load(UUID uuid, String name);

    PlayerData loadByName(String name);

    void save(PlayerData data);

    /**
     * Atomically buys a permanent cosmetic and returns the authoritative player data.
     * Implementations must never replace an existing cosmetic collection with a stale copy.
     */
    CosmeticPurchase purchaseCosmetic(UUID uuid, String name, String cosmeticId, long price);

    void close();
}
