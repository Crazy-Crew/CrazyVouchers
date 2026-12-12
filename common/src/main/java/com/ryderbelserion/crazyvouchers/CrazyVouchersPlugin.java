package com.ryderbelserion.crazyvouchers;

import com.google.gson.Gson;
import com.ryderbelserion.crazyvouchers.objects.history.VoucherDetails;
import com.ryderbelserion.crazyvouchers.storage.cache.CacheManager;
import com.ryderbelserion.fusion.core.FusionCore;
import us.crazycrew.crazyvouchers.api.objects.other.PluginVersion;
import com.ryderbelserion.crazyvouchers.storage.StorageManager;
import com.ryderbelserion.crazyvouchers.storage.holder.StorageHolder;
import com.ryderbelserion.fusion.config.properties.PropertyManager;
import com.ryderbelserion.fusion.files.enums.FileAction;
import com.ryderbelserion.fusion.files.enums.FileType;
import org.jspecify.annotations.NonNull;
import us.crazycrew.crazyvouchers.VouchersProvider;
import us.crazycrew.crazyvouchers.api.adapters.AbstractSenderAdapter;
import us.crazycrew.crazyvouchers.api.config.ConfigManager;
import us.crazycrew.crazyvouchers.api.config.types.DatabaseKeys;
import us.crazycrew.crazyvouchers.api.config.types.RootKeys;
import us.crazycrew.crazyvouchers.api.enums.FileKeys;
import us.crazycrew.crazyvouchers.api.enums.messages.Message;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.api.objects.FusionKey;
import com.ryderbelserion.fusion.files.FileManager;
import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.CommentedConfigurationNode;
import us.crazycrew.crazyvouchers.api.CrazyVouchers;
import us.crazycrew.crazyvouchers.api.enums.other.FileSystem;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public abstract class CrazyVouchersPlugin<S, F extends FusionCore<S>, A extends AbstractSenderAdapter<Component, S, VoucherDetails>> extends CrazyVouchers<Component, S, VoucherDetails, A> {

    protected final ConfigManager configManager;
    protected final FileManager fileManager;
    protected final F fusion;

    public CrazyVouchersPlugin(@NonNull final F fusion, @NonNull final Path path) {
        super(path);

        this.configManager = new ConfigManager(path);
        this.fileManager = fusion.getFileRegistry();
        this.fusion = fusion;
    }

    protected PluginVersion.VersionInfo versionInfo;
    protected StorageManager storageManager;
    protected StorageHolder storageHolder;
    protected CacheManager cacheManager;
    protected PropertyManager config;

    @Override
    public void init() {
        this.configManager.init();

        this.config = this.configManager.getConfig();

        this.cacheManager = new CacheManager();

        this.storageManager = new StorageManager(this);

        this.storageHolder = this.storageManager.init();

        final Path version = this.path.resolve("version.json");

        try {
            Files.deleteIfExists(version);
        } catch (final IOException exception) {
            this.fusion.log(Level.warn, "<red>Failed to delete version.json! (<gold>%s</gold>)", exception.getMessage());
        }

        final Path locale = this.path.resolve("locale");
        final Path path = this.path.resolve("messages.yml");

        final boolean isPresent = Files.exists(path);

        if (!isPresent && Files.exists(this.path.resolve("Messages.yml"))) { // if messages.yml isn't present, copy Messages.yml to messages.yml
            move(this.path.resolve("Messages.yml"), path);
        }

        if (!isPresent) { // if messages.yml isn't present, copy en-US.yml!
            move(locale.resolve("en-US.yml"), path);
        }

        for (final FileKeys file : FileKeys.values()) {
            switch (file.getFileType()) {
                case JSON -> this.fileManager.extractFile(file.getName());
                default -> file.addFile();
            }
        }

        try (final BufferedReader reader = Files.newBufferedReader(version)) {
            this.versionInfo = new Gson().fromJson(reader, PluginVersion.VersionInfo.class);
        } catch (final Exception exception) {
            this.versionInfo = new PluginVersion.VersionInfo("N/A", "N/A", new PluginVersion.GitInfo(
                    "N/A",
                    "N/A"
            ));

            this.fusion.log(true, Level.error, "Failed to read version.json! (%s)", exception.getMessage());
        }

        loadExamples();

        this.fileManager.addFolder(locale, FileType.YAML);

        final FileSystem system = this.config.getProperty(RootKeys.file_system);

        switch (system) {
            case SINGLE -> this.fileManager.addFile(this.path.resolve("codes.yml"), FileType.YAML).addFile(this.path.resolve("vouchers.yml"), FileType.YAML);

            case MULTIPLE -> this.fileManager.addFolder(this.path.resolve("codes"), FileType.YAML).addFolder(this.path.resolve("vouchers"), FileType.YAML);
        }

        VouchersProvider.register(this);
    }

    @Override
    public void disable() {

    }

    @Override
    public void reload() {
        this.fusion.reload();

        final Path version = this.path.resolve("version.json");

        try {
            Files.deleteIfExists(version);
        } catch (final IOException exception) {
            this.fusion.log(Level.warn, "<red>Failed to delete version.json! (<gold>%s</gold>)", exception.getMessage());
        }

        this.fileManager.refresh(false).purge();

        for (final FileKeys file : FileKeys.values()) {
            switch (file.getFileType()) {
                case JSON -> file.addFile(List.of(
                        FileAction.EXTRACT_FILE,
                        FileAction.KEEP_FILE
                ));
                default -> file.addFile();
            }
        }

        this.configManager.reload();

        this.storageHolder.save();

        loadExamples();

        final Path locale = this.path.resolve("locale");

        this.fileManager.addFolder(locale, FileType.YAML);

        loadMessages();

        final FileSystem system = this.config.getProperty(RootKeys.file_system);

        switch (system) {
            case SINGLE -> this.fileManager.addFile(this.path.resolve("codes.yml"), FileType.YAML).addFile(this.path.resolve("vouchers.yml"), FileType.YAML);

            case MULTIPLE -> this.fileManager.addFolder(this.path.resolve("codes"), FileType.YAML).addFolder(this.path.resolve("vouchers"), FileType.YAML);
        }
    }

    @Override
    public void loadMessages() {
        final List<Path> paths = this.fileManager.getFilesByPath(this.path.resolve("locale"), ".yml");

        paths.add(this.path.resolve("messages.yml")); // add to list

        this.fusion.getMessageRegistry().init(action -> {
            for (final Path path : paths) {
                this.fileManager.getYamlFile(path).ifPresentOrElse(customFile -> {
                    final String fileName = customFile.getName();

                    final FusionKey key = FusionKey.key(namespace, fileName.equalsIgnoreCase("messages.yml") ? "default" : fileName.toLowerCase());

                    this.fusion.log(Level.warn, "<gold>Key: %s", key.asString());

                    final CommentedConfigurationNode configuration = customFile.getConfig();

                    for (final Message message : Message.values()) {
                        message.addKey(action, customFile, configuration, key);
                    }
                }, () -> this.fusion.log(Level.info, "Path %s not found in cache.".formatted(path)));
            }
        });
    }

    @Override
    public void loadExamples() {
        final PropertyManager config = this.configManager.getConfig();

        if (config.getProperty(RootKeys.update_examples_folder)) {
            final Path examples = this.path.resolve("examples");

            if (Files.exists(examples)) {
                try (final Stream<Path> values = Files.walk(examples)) {
                    values.sorted(Comparator.reverseOrder()).forEach(path -> { // sorted in reverse order, to ensure the directories are empty first.
                        try {
                            this.fusion.log(Level.warn, "Successfully deleted path %s, re-generating the examples later.", path);

                            Files.delete(path);
                        } catch (final IOException exception) {
                            this.fusion.log(Level.warn, "<red>Failed to delete %s in loop. (<gold>%s</gold>)", path, exception.getMessage());
                        }
                    });
                } catch (final Exception exception) {
                    this.fusion.log(Level.warn, "<red>Failed to delete %s. (<gold>%s</gold>)", examples, exception.getMessage());
                }
            }

            this.fileManager.extractFolder("vouchers", FileType.YAML, examples);
            this.fileManager.extractFolder("codes", FileType.YAML, examples);
            this.fileManager.extractFolder("locale", FileType.YAML, examples);

            List.of(
                    "config.yml",
                    "codes.yml",
                    "vouchers.yml"
            ).forEach(file -> this.fileManager.extractFile(file, examples.resolve(file)));
        }
    }

    @Override
    public @NonNull String formatTime(final long timestamp) {
        return Instant.ofEpochSecond(timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a"));
    }

    @Override
    public @NonNull List<Path> getVoucherFiles() {
        return this.config.getProperty(RootKeys.file_system) == FileSystem.MULTIPLE ? this.fileManager.getFilesByPath(this.path.resolve("vouchers"), ".yml") : List.of(this.path.resolve("vouchers.yml"));
    }

    @Override
    public @NonNull List<Path> getCodeFiles() {
        return this.config.getProperty(RootKeys.file_system) == FileSystem.MULTIPLE ? this.fileManager.getFilesByPath(this.path.resolve("codes"), ".yml") : List.of(this.path.resolve("codes.yml"));
    }

    @Override
    public @NonNull ConfigManager getConfigManager() {
        return this.configManager;
    }

    @Override
    public @NonNull F getFusion() {
        return this.fusion;
    }

    @Override
    public @NonNull StorageHolder getStorageHolder() {
        return this.storageHolder;
    }

    @Override
    public final int queryTime() {
        return this.config.getProperty(DatabaseKeys.query_timeout);
    }

    @Override
    public final int timeout() {
        return this.config.getProperty(RootKeys.future_timeout);
    }

    @Override
    public final PluginVersion.@NonNull VersionInfo getVersionInfo() {
        return this.versionInfo;
    }

    public @NonNull final CacheManager getCacheManager() {
        return this.cacheManager;
    }

    public void move(@NonNull final Path input, @NonNull final Path output) {
        if (Files.exists(input)) {
            try {
                Files.move(input, output, StandardCopyOption.REPLACE_EXISTING);
            } catch (final IOException exception) {
                this.fusion.log(true, Level.error, "<red>Failed to copy <gold>%s</gold> to <gold>%s</gold>. (<gold>%s</gold>)", input, output, exception.getMessage());
            }
        }
    }
}