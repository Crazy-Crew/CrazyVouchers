package com.ryderbelserion.crazyvouchers.storage.holder;

import com.ryderbelserion.crazyvouchers.objects.history.VoucherEntry;
import com.ryderbelserion.crazyvouchers.storage.impl.ConnectionFactory;
import com.ryderbelserion.fusion.api.exceptions.FusionException;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import com.ryderbelserion.crazyvouchers.objects.history.VoucherDetails;
import us.crazycrew.crazyvouchers.api.storage.AbstractStorageHolder;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@NullMarked
public final class StorageHolder extends AbstractStorageHolder<VoucherDetails, VoucherEntry> {

    private final ConnectionFactory factory;

    public StorageHolder(final ConnectionFactory factory) {
        this.factory = factory;
    }

    @ApiStatus.Internal
    @Override
    public Connection getConnection() {
        try {
            return this.factory.getConnection();
        } catch (final SQLException exception) {
            throw new FusionException("Failed to get connection. (%s)".formatted(exception.getMessage()));
        }
    }

    @Override
    public AbstractStorageHolder migrate() {
        this.factory.migrate();

        return this;
    }

    @Override
    public StorageHolder init() {
        this.factory.init();

        return this;
    }

    @Override
    public AbstractStorageHolder post() {
        this.factory.post();

        return this;
    }

    @Override
    public StorageHolder save() {
        this.factory.save();

        return this;
    }

    @Override
    public StorageHolder stop() {
        this.factory.stop();

        return this;
    }

    @Override
    public void removeUser(final UUID uuid) {
        this.factory.removeUser(uuid);
    }

    @Override
    public void addUser(final UUID uuid) {
        this.factory.addUser(uuid);
    }

    @Override
    public boolean hasUser(final UUID uuid) {
        return this.factory.hasUser(uuid);
    }

    @Override
    public void addOfflineVoucher(final UUID uuid, final String voucher_id, final int amount) {
        this.factory.addOfflineVoucher(uuid, voucher_id, Math.max(1, amount));
    }

    @Override
    public void updateOfflineVoucher(final UUID uuid, final String voucher_id, final int amount) {
        this.factory.updateOfflineVoucher(uuid, voucher_id, Math.max(1, amount));
    }

    @Override
    public void removeOfflineVoucher(final VoucherDetails voucher) {
        this.factory.removeOfflineVoucher(voucher);
    }

    @Override
    public void removeOfflineVouchers(final List<VoucherDetails> vouchers) {
        this.factory.removeOfflineVouchers(vouchers);
    }

    @Override
    public List<VoucherDetails> getOfflineVouchers(final UUID uuid) {
        return this.factory.getOfflineVouchers(uuid);
    }

    @Override
    public boolean hasOfflineVoucher(final String voucher_id) {
        return this.factory.hasOfflineVoucher(voucher_id);
    }

    @Override
    public boolean hasOfflinePlayer(final UUID uuid) {
        return this.factory.hasOfflinePlayer(uuid);
    }

    // dupe protection start
    @Override
    public boolean isVoucherProtected(final UUID voucher_id) {
        return this.factory.isVoucherProtected(voucher_id);
    }

    @Override
    public void removeProtectedVoucher(final String voucher_id) {
        removeProtectedVoucher(UUID.fromString(voucher_id));
    }

    @Override
    public void removeProtectedVoucher(final UUID voucher_id) {
        this.factory.removeProtectedVoucher(voucher_id);
    }

    @Override
    public void addProtectedVoucher(final UUID voucher_id, final UUID uuid) {
        this.factory.addProtectedVoucher(voucher_id, uuid);
    }
    // dupe protection end

    // generic voucher checks start
    @Override
    public boolean isVoucherRedeemed(final String voucher_id) {
        return this.factory.isVoucherRedeemed(voucher_id);
    }

    @Override
    public void removeRedeemedVoucher(final String voucher_id) {
        this.factory.removeRedeemedVoucher(voucher_id);
    }

    @Override
    public void addRedeemedVoucher(final String voucher_id, final UUID uuid, final int amount) {
        this.factory.addRedeemedVoucher(voucher_id, uuid, Math.max(1, amount));
    }

    @Override
    public int getVoucherLimit(final String voucher_id, final UUID uuid) {
        return this.factory.getVoucherLimit(voucher_id, uuid);
    }

    @Override
    public void incrementVoucherLimit(final String voucher_id, final UUID uuid) {
        this.factory.incrementVoucherLimit(voucher_id, uuid);
    }
    // generic voucher checks end

    // generic code checks start
    @Override
    public boolean isCodeRedeemed(final String code) {
        return this.factory.isCodeRedeemed(code);
    }

    @Override
    public void removeRedeemedCode(final String code) {
        this.factory.removeRedeemedCode(code);
    }

    @Override
    public void addRedeemedCode(final String code, final UUID uuid) {
        this.factory.addRedeemedCode(code, uuid);
    }

    @Override
    public int getCodeLimit(final String code, final UUID uuid) {
        return this.factory.getCodeLimit(code, uuid);
    }

    @Override
    public void incrementCodeLimit(final String code, final UUID uuid) {
        this.factory.incrementCodeLimit(code, uuid);
    }

    @Override
    public List<VoucherEntry> getRedeemedVouchersByPage(final UUID uuid, final int page, final int perPage) {
        return this.factory.getRedeemedVouchersByPage(uuid, page, perPage);
    }

    @Override
    public List<VoucherEntry> getRedeemedVouchers(final UUID uuid) {
        return this.factory.getRedeemedVouchers(uuid);
    }

    @Override
    public int countRedeemedVouchers(final UUID uuid) {
        return this.factory.countRedeemedVouchers(uuid);
    }

    @Override
    public List<VoucherEntry> getRedeemedCodesByPage(final UUID uuid, final int page, final int perPage) {
        return this.factory.getRedeemedCodesByPage(uuid, page, perPage);
    }

    @Override
    public List<VoucherEntry> getRedeemedCodes(final UUID uuid) {
        return this.factory.getRedeemedCodes(uuid);
    }

    @Override
    public int countRedeemedCodes(final UUID uuid) {
        return this.factory.countRedeemedCodes(uuid);
    }
    // generic code checks stop

    public boolean tableExists(final String table) {
        return this.factory.tableExists(table);
    }
}