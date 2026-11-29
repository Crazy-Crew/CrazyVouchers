package us.crazycrew.crazyvouchers.api.objects.interfaces;

import org.jspecify.annotations.NullMarked;
import java.util.UUID;

@NullMarked
public abstract class AbstractVoucherEntry extends AbstractVoucherDetails {

    public AbstractVoucherEntry(final UUID uuid, final String id) {
        super(uuid, id);
    }

    public abstract int getRedeemLimit();

    public abstract String getTimestamp();

    public abstract int getPosition();
}