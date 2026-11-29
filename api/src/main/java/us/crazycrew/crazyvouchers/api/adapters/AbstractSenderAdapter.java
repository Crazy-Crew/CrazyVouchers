package us.crazycrew.crazyvouchers.api.adapters;

import com.ryderbelserion.fusion.api.FusionProvider;
import com.ryderbelserion.fusion.api.objects.FusionKey;
import com.ryderbelserion.fusion.core.api.registry.message.MessageRegistry;
import com.ryderbelserion.fusion.kyori.FusionKyori;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NonNull;
import us.crazycrew.crazyvouchers.VouchersProvider;
import us.crazycrew.crazyvouchers.api.CrazyVouchers;
import us.crazycrew.crazyvouchers.api.objects.interfaces.AbstractVoucherDetails;
import us.crazycrew.crazyvouchers.api.storage.AbstractStorageHolder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public abstract class AbstractSenderAdapter<C, S, AD extends AbstractVoucherDetails> {

    protected final FusionKyori<S> fusion = (FusionKyori<S>) FusionProvider.api();

    protected final MessageRegistry registry = this.fusion.getMessageRegistry();

    protected final CrazyVouchers<C, S, AD, ?> instance = VouchersProvider.api();

    protected final AbstractStorageHolder holder = this.instance.getStorageHolder();

    protected final S sender;

    public AbstractSenderAdapter(@NonNull final S sender) {
        this.sender = sender;
    }

    public abstract UUID getUniqueId();

    public abstract String getName();

    public abstract void sendActionBar(@NonNull final FusionKey id, @NonNull final Map<String, String> placeholders);

    public abstract void sendMessage(@NonNull final FusionKey id, @NonNull final Map<String, String> placeholders);

    public abstract C getComponent(@NonNull final FusionKey id, @NonNull final Map<String, String> placeholders);

    public abstract String getMessage(@NonNull final FusionKey id, @NonNull final Map<String, String> placeholders);

    public String getMessage(@NonNull final FusionKey id) {
        return getMessage(id, Map.of());
    }

    public C getComponent(@NonNull final FusionKey id) {
        return getComponent(id, new HashMap<>());
    }

    public void sendActionBar(@NonNull final FusionKey id) {
        sendActionBar(id, new HashMap<>());
    }

    public void sendMessage(@NonNull final FusionKey id) {
        sendMessage(id, new HashMap<>());
    }

    public AbstractSenderAdapter<C, S, AD> init() {
        final UUID uuid = this.getUniqueId();

        if (this.holder.hasUser(uuid)) {
            return this;
        }

        this.holder.addUser(uuid);

        return this;
    }

    public abstract void addOfflineVoucher(final String id, final int amount);

    public abstract void removeOfflineVouchers(final List<AD> vouchers);

    public abstract void removeOfflineVoucher(final AD voucher);

    public abstract List<AD> getOfflineVouchers();

    public abstract boolean hasOfflinePlayer();

    public abstract boolean hasOfflineVoucher(final String id);

    public abstract <T> T getSender();

    public abstract boolean isConsole();

    public abstract FusionKey getLocaleKey();

    @ApiStatus.Internal
    public abstract void setLocale(final String locale);

    public String getLocale() {
        return getLocaleKey().asString();
    }
}