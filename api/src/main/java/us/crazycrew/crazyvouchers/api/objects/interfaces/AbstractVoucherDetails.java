package us.crazycrew.crazyvouchers.api.objects.interfaces;

import org.jspecify.annotations.NullMarked;
import java.util.UUID;

@NullMarked
public abstract class AbstractVoucherDetails {

    protected final UUID uuid;
    protected final String id;

    public AbstractVoucherDetails(final UUID uuid, final String id) {
        this.uuid = uuid;
        this.id = id;
    }

    public String getVoucherId() {
        return this.id;
    }

    public UUID getPlayerId() { // map to audience
        return this.uuid;
    }
}