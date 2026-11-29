package com.ryderbelserion.crazyvouchers.storage.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.ryderbelserion.crazyvouchers.objects.history.VoucherEntry;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class CacheManager {

    private final Cache<UUID, Map<Integer, List<VoucherEntry>>> history = Caffeine.newBuilder().expireAfterWrite(10, TimeUnit.MINUTES).build();

    public void addVoucherEntry(final UUID uuid, final int position, final List<VoucherEntry> history) {
        this.history.put(uuid, Map.of(position, history));
    }

    public void removeVoucherEntries(final UUID uuid) { // remove
        this.history.invalidate(uuid);
    }

    public List<VoucherEntry> getVoucherEntries(final UUID uuid, final int position) {
        final Map<Integer, List<VoucherEntry>> entries = this.history.getIfPresent(uuid);

        if (entries == null || entries.isEmpty()) {
            return List.of();
        }

        return entries.getOrDefault(position, List.of());
    }
}