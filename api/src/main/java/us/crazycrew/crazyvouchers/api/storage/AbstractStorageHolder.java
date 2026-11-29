package us.crazycrew.crazyvouchers.api.storage;

import org.jetbrains.annotations.ApiStatus;
import us.crazycrew.crazyvouchers.api.objects.interfaces.AbstractVoucherDetails;
import us.crazycrew.crazyvouchers.api.objects.interfaces.AbstractVoucherEntry;
import java.sql.Connection;

public abstract class AbstractStorageHolder<VD extends AbstractVoucherDetails, VH extends AbstractVoucherEntry> extends AbstractUserHolder<VD, VH> {

    @ApiStatus.Internal
    protected abstract Connection getConnection();

    public abstract AbstractStorageHolder migrate();

    public abstract AbstractStorageHolder init();

    public abstract AbstractStorageHolder post();

    public abstract AbstractStorageHolder save();

    public abstract AbstractStorageHolder stop();
}