package us.crazycrew.crazyvouchers.api.storage;

import org.jetbrains.annotations.ApiStatus;
import us.crazycrew.crazyvouchers.api.objects.interfaces.AbstractVoucherDetails;
import us.crazycrew.crazyvouchers.api.objects.interfaces.AbstractVoucherEntry;
import java.util.List;
import java.util.UUID;

@ApiStatus.Internal
public abstract class AbstractUserHolder<VD extends AbstractVoucherDetails, VH extends AbstractVoucherEntry> {

    public abstract void removeUser(final UUID uuid);

    public abstract void addUser(final UUID uuid);

    public abstract boolean hasUser(final UUID uuid);

    public abstract void addOfflineVoucher(final UUID uuid, final String id, final int amount);

    public abstract void updateOfflineVoucher(final UUID uuid, final String id, final int amount);

    public abstract void removeOfflineVouchers(final List<VD> vouchers);

    public abstract void removeOfflineVoucher(final VD voucher);

    public abstract List<VD> getOfflineVouchers(final UUID uuid);

    public abstract boolean hasOfflinePlayer(final UUID uuid);

    public abstract boolean hasOfflineVoucher(final String id);

    public abstract boolean isVoucherProtected(final UUID id);

    public boolean isVoucherProtected(final String id) {
        return isVoucherProtected(UUID.fromString(id));
    }

    public void removeProtectedVoucher(final String id) {
        removeProtectedVoucher(UUID.fromString(id));
    }

    public abstract void removeProtectedVoucher(final UUID id);

    public abstract void addProtectedVoucher(final UUID id, final UUID uuid);

    public void addProtectedVoucher(final String id, final String uuid) {
        addProtectedVoucher(UUID.fromString(id), UUID.fromString(uuid));
    }

    public abstract boolean isVoucherRedeemed(final String id);

    public abstract void removeRedeemedVoucher(final String id);

    public abstract void addRedeemedVoucher(final String id, final UUID uuid, final int amount);

    public void addRedeemedVoucher(final String id, final UUID uuid) {
        addRedeemedVoucher(id, uuid, 1);
    }

    public abstract List<VH> getRedeemedVouchersByPage(final UUID uuid, final int page, final int perPage);

    public abstract List<VH> getRedeemedVouchers(final UUID uuid);

    public abstract int countRedeemedVouchers(final UUID uuid);

    public abstract int getVoucherLimit(final String id, final UUID uuid);

    public abstract void incrementVoucherLimit(final String id, final UUID uuid);

    public abstract boolean isCodeRedeemed(final String code);

    public abstract void removeRedeemedCode(final String code);

    public abstract void addRedeemedCode(final String code, final UUID uuid);

    public void addRedeemedCode(final String code, final String uuid) {
        addRedeemedCode(code, UUID.fromString(uuid));
    }

    public abstract int getCodeLimit(final String code, final UUID uuid);

    public abstract void incrementCodeLimit(final String code, final UUID uuid);

    public abstract List<VH> getRedeemedCodesByPage(final UUID uuid, final int page, final int perPage);

    public abstract List<VH> getRedeemedCodes(final UUID uuid);

    public abstract int countRedeemedCodes(final UUID uuid);
}