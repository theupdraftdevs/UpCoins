package dev.updraft.upcoins.storage;

import dev.updraft.upcoins.model.PlayerData;

public record CosmeticPurchase(Status status, PlayerData data) {
    public enum Status {
        PURCHASED,
        ALREADY_OWNED,
        INSUFFICIENT_FUNDS
    }
}
