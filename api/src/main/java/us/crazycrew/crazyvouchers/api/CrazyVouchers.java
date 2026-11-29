package us.crazycrew.crazyvouchers.api;

import com.ryderbelserion.fusion.kyori.FusionKyori;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import us.crazycrew.crazyvouchers.api.adapters.AbstractSenderAdapter;
import us.crazycrew.crazyvouchers.api.config.ConfigManager;
import us.crazycrew.crazyvouchers.api.objects.interfaces.AbstractVoucherDetails;
import us.crazycrew.crazyvouchers.api.objects.other.PluginVersion;
import us.crazycrew.crazyvouchers.api.registry.AbstractUserRegistry;
import us.crazycrew.crazyvouchers.api.storage.AbstractStorageHolder;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@NullMarked
public abstract class CrazyVouchers<C, S, AD extends AbstractVoucherDetails, A extends AbstractSenderAdapter<C, S, AD>> {

    public static final UUID CONSOLE_UUID = new UUID(0, 0);
    public static final String CONSOLE_NAME = "Console";
    public static final String namespace = "crazyvouchers";

    protected final Path path;

    public CrazyVouchers(final Path path) {
        this.path = path;
    }

    public abstract List<Path> getVoucherFiles();

    public abstract List<Path> getCodeFiles();

    public abstract A getSenderAdapter(final UUID uuid);

    public abstract AbstractUserRegistry<C, S, AD, A> getUserRegistry();

    public abstract AbstractStorageHolder getStorageHolder();

    public abstract PluginVersion.VersionInfo getVersionInfo();

    public abstract String formatTime(final long timestamp);

    @ApiStatus.Internal
    public abstract ConfigManager getConfigManager();

    @ApiStatus.Internal
    public abstract FusionKyori getFusion();

    public Path getDataPath() {
        return this.path;
    }

    @ApiStatus.Internal
    public abstract void loadMessages();

    @ApiStatus.Internal
    public abstract void loadExamples();

    public abstract void updateVouchers();

    public abstract void loadVouchers();

    public abstract void updateCodes();

    public abstract void loadCodes();

    @ApiStatus.Internal
    public abstract void disable();

    @ApiStatus.Internal
    public abstract void reload();

    @ApiStatus.Internal
    public abstract void init();

    public abstract int queryTime();

    @ApiStatus.Internal
    public abstract int timeout();
}