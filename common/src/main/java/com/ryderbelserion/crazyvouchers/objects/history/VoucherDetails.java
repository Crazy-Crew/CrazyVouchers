package com.ryderbelserion.crazyvouchers.objects.history;

import org.jspecify.annotations.NullMarked;
import us.crazycrew.crazyvouchers.api.objects.interfaces.AbstractVoucherDetails;
import java.util.UUID;

@NullMarked
public class VoucherDetails extends AbstractVoucherDetails {

    private int amount;

    public VoucherDetails(final UUID uuid, final String id, final int amount) {
        super(uuid, id);

        this.amount = amount;
    }

    public int getAmount() {
        return this.amount;
    }

    // used for leftover values if inventory is full.
    public void setAmount(final int amount) {
        this.amount = amount;
    }
}