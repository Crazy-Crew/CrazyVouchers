package com.ryderbelserion.crazyvouchers.objects.history;

import org.jspecify.annotations.NullMarked;
import us.crazycrew.crazyvouchers.api.objects.interfaces.AbstractVoucherEntry;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@NullMarked
public class VoucherEntry extends AbstractVoucherEntry {

    private final int redeemLimit;
    private final long timestamp;
    private final int position;

    public VoucherEntry(final String id, final int position, final UUID uuid, final int redeemLimit, final long timestamp) {
        super(uuid, id);

        this.redeemLimit = redeemLimit;
        this.timestamp = timestamp;
        this.position = position;
    }

    @Override
    public int getRedeemLimit() {
        return this.redeemLimit;
    }

    @Override
    public String getTimestamp() { //todo() get/store player timezone
        return Instant.ofEpochSecond(this.timestamp).atZone(ZoneId.systemDefault()).toLocalDateTime()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a"));
    }

    @Override
    public int getPosition() {
        return this.position;
    }
}