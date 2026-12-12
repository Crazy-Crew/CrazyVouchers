package com.ryderbelserion.crazyvouchers.storage.impl.sql;

import com.ryderbelserion.crazyvouchers.CrazyVouchersPlugin;
import com.ryderbelserion.crazyvouchers.storage.impl.file.FlatFactory;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.api.exceptions.FusionException;
import com.zaxxer.hikari.HikariDataSource;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullUnmarked;
import com.ryderbelserion.crazyvouchers.objects.history.VoucherDetails;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public abstract class SqlFactory extends FlatFactory {

    protected final String create_offline_vouchers_table = "create table if not exists offline_vouchers(%s, %s, %s)".formatted(
            "voucher_id varchar(36) not null primary key",
            "player_uuid varchar(36) not null",
            "amount int not null"
    );

    protected final String index_offline_uuid = "create index if not exists idx_offline_vouchers_player_uuid on offline_vouchers(player_uuid)"; // set index on player uuid

    protected final String create_vouchers_redeemed_table = "create table if not exists vouchers_redeemed(%s, %s, %s, %s)".formatted(
            "voucher_id varchar(36) not null",
            "player_uuid varchar(36) not null",
            "redeem_limit bigint not null", // tracks how many times they redeemed this type of voucher. only useful if the dupe protection option is off.
            "timestamp_redeemed bigint"
    ); // store vouchers for things like a redeem limit

    protected final String index_vouchers_uuid = "create index if not exists idx_vouchers_redeemed_player_uuid on vouchers_redeemed(player_uuid)"; // set index on player uuid

    protected final String index_vouchers_id = "create index if not exists idx_vouchers_redeemed_id on vouchers_redeemed(voucher_id)";

    protected final String create_vouchers_tracker_table = "create table if not exists vouchers_tracker(%s, %s, %s)".formatted(
            "voucher_id varchar(36) not null",
            "player_uuid varchar(36) not null",
            "timestamp_redeemed bigint"
    ); // tracks vouchers for when dupe protection is enabled

    protected final String index_tracker_uuid = "create index if not exists idx_vouchers_tracker_player_uuid on vouchers_tracker(player_uuid)"; // set index on player uuid

    protected final String index_tracker_id = "create index if not exists idx_vouchers_tracker_voucher_id on vouchers_tracker(voucher_id)";

    protected final String create_vouchers_dupe_table = "create table if not exists vouchers_dupe_attempts(%s, %s)".formatted(
            "player_uuid varchar(36) not null",
            "timestamp_attempted bigint"
    ); // track players who tried to use a duplicated voucher.

    protected final String create_users_table = "create table if not exists vouchers_players(%s)".formatted("player_uuid varchar(36) primary key"); // stores user data

    protected final String create_codes_table = "create table if not exists codes_redeemed(%s, %s, %s, %s)".formatted(
            "code varchar(64) not null", // voucher code
            "player_uuid varchar(36) not null", // player uuid,
            "redeem_limit bigint not null", // tracks how many times it was redeemed
            "timestamp_redeemed bigint" // time stamp
    );

    protected final String index_codes_uuid = "create index if not exists idx_code_player_uuid on codes_redeemed(player_uuid)";

    protected final String index_codes_id = "create index if not exists idx_code_id on codes_redeemed(code)";
    
    protected HikariDataSource source;
    
    public SqlFactory(final CrazyVouchersPlugin plugin, final String impl) {
        super(plugin, impl);
    }

    public abstract String url();

    @Override
    public void init() {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = getConnection()) {
                if (connection == null) {
                    return;
                }

                connection.setAutoCommit(false);

                try (final Statement statement = connection.createStatement()) {
                    statement.setQueryTimeout(queryTimeout());

                    statement.addBatch(this.create_offline_vouchers_table);
                    statement.addBatch(this.index_offline_uuid);

                    statement.addBatch(this.create_users_table);

                    statement.addBatch(this.create_vouchers_tracker_table);
                    statement.addBatch(this.index_tracker_uuid);
                    statement.addBatch(this.index_tracker_id);

                    statement.addBatch(this.create_vouchers_dupe_table);

                    statement.addBatch(this.create_vouchers_redeemed_table);
                    statement.addBatch(this.index_vouchers_uuid);
                    statement.addBatch(this.index_vouchers_id);

                    statement.addBatch(this.create_codes_table);
                    statement.addBatch(this.index_codes_uuid);
                    statement.addBatch(this.index_codes_id);

                    statement.executeBatch();

                    connection.commit();
                } catch (final SQLException exception) {
                    connection.rollback();
                } finally {
                    connection.setAutoCommit(true);
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public void stop() {
        try {
            final Connection connection = getConnection();

            if (connection != null) {
                connection.close();
            }
        } catch (final SQLException exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public void save() {

    }

    @Override
    public void addUser(final UUID uuid) {
        if (hasUser(uuid)) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("insert into vouchers_players(player_uuid) values (?)")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, uuid.toString());

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public void removeUser(final UUID uuid) {
        if (!hasUser(uuid)) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("delete from vouchers_players where player_uuid=?")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, uuid.toString());

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public boolean hasUser(final UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select 1 from vouchers_players where player_uuid=? limit 1")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, uuid.toString());

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return false;
        }).completeOnTimeout(false, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    public void addOfflineVoucher(final UUID uuid, final String id, final int amount) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("insert into offline_vouchers(voucher_id, player_uuid, amount) values (?, ?, ?)")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, id);
                statement.setString(2, uuid.toString());
                statement.setInt(3, amount);

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public void updateOfflineVoucher(final UUID uuid, final String id, final int amount) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("update offline_vouchers set amount = amount+? where voucher_id=? and player_uuid=?")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setInt(1, amount);
                statement.setString(2, id);
                statement.setString(3, String.valueOf(uuid));

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        });
    }

    @Override
    public boolean hasOfflineVoucher(final String id) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select 1 from offline_vouchers where voucher_id=? limit 1")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, String.valueOf(id));

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return false;
        }).completeOnTimeout(false, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    public boolean hasOfflinePlayer(final UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select 1 from offline_vouchers where player_uuid=? limit 1")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, String.valueOf(uuid));

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return false;
        }).completeOnTimeout(false, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    public List<VoucherDetails> getOfflineVouchers(final UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            final List<VoucherDetails> vouchers = new ArrayList<>();

            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select voucher_id, amount from offline_vouchers where player_uuid=?")) {
                statement.setString(1, uuid.toString());

                try (final ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        vouchers.add(new VoucherDetails(
                                uuid,
                                resultSet.getString("voucher_id"),
                                resultSet.getInt("amount")
                        ));
                    }
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return vouchers;
        }).join();
    }

    @Override
    public void removeOfflineVouchers(final List<VoucherDetails> vouchers) { // do not set any timeout, we want this to finish.
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection()) {
                connection.setAutoCommit(false);

                try (final PreparedStatement index = connection.prepareStatement("update offline_vouchers set amount = ? where voucher_id=? and player_uuid=?");
                     final PreparedStatement purge = connection.prepareStatement("delete from offline_vouchers where voucher_id=?")) {
                    for (final VoucherDetails voucher : vouchers) {
                        final int amount = voucher.getAmount();
                        final String id = voucher.getVoucherId();

                        if (amount <= 0) {
                            purge.setString(1, id);
                            purge.addBatch();
                        } else {
                            index.setInt(1, amount);
                            index.setString(2, id);
                            index.setString(3, String.valueOf(voucher.getPlayerId()));

                            index.addBatch();
                        }
                    }

                    index.executeBatch();
                    purge.executeBatch();

                    connection.commit();
                } catch (final SQLException exception) {
                    exception.printStackTrace();

                    connection.rollback();
                } finally {
                    connection.setAutoCommit(true);
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        });
    }

    @Override
    public void removeOfflineVoucher(final VoucherDetails voucher) {
        removeOfflineVouchers(List.of(voucher));
    }

    @Override
    public boolean isVoucherProtected(final UUID id) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select 1 from vouchers_tracker where voucher_id=? limit 1")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, id.toString());

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return false;
        }).completeOnTimeout(false, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    public void addProtectedVoucher(final UUID id, final UUID uuid) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("insert into vouchers_tracker(voucher_id, player_uuid, timestamp_redeemed) values (?, ?, ?)")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, id.toString());
                statement.setString(2, uuid.toString());
                statement.setLong(3, Instant.now().getEpochSecond());

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public void removeProtectedVoucher(final UUID id) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("delete from vouchers_tracker where voucher_id=?")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, id.toString());

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public boolean isVoucherRedeemed(final String id) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select 1 from vouchers_redeemed where voucher_id=? limit 1")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, id);

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return false;
        }).completeOnTimeout(false, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    public int getVoucherLimit(final String id, final UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select redeem_limit from vouchers_redeemed where voucher_id=? and player_uuid=? limit 1")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, id);
                statement.setString(2, uuid.toString());

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? resultSet.getInt("redeem_limit") : -1;
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return -1;
        }).completeOnTimeout(-1, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    public void incrementVoucherLimit(final String id, final UUID uuid) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("update vouchers_redeemed set redeem_limit = redeem_limit+1 where voucher_id=? and player_uuid=?")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, id);
                statement.setString(2, uuid.toString());

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public int countRedeemedVouchers(final UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select count(*) from vouchers_redeemed where player_uuid=?")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, uuid.toString());

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? resultSet.getInt(1) : 0;
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return -1;
        }).completeOnTimeout(-1, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    public void addRedeemedVoucher(final String id, final UUID uuid, final int amount) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("insert into vouchers_redeemed(voucher_id, player_uuid, redeem_limit, timestamp_redeemed) values (?, ?, ?, ?)")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, id);
                statement.setString(2, uuid.toString());
                statement.setInt(3, amount);
                statement.setLong(4, Instant.now().getEpochSecond());

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public void removeRedeemedVoucher(final String id) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("delete from vouchers_redeemed where voucher_id=?")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, id);

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public void addRedeemedCode(final String code, final UUID uuid) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("insert into codes_redeemed(code, player_uuid, redeem_limit, timestamp_redeemed) values (?, ?, ?, ?)")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, code);
                statement.setString(2, uuid.toString());
                statement.setInt(3, 1); // redeemed once already
                statement.setLong(4, Instant.now().getEpochSecond());

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public void removeRedeemedCode(final String code) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("delete from codes_redeemed where code=?")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, code);

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        }).orTimeout(timeout(), TimeUnit.SECONDS);
    }

    @Override
    public boolean isCodeRedeemed(final String code) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select 1 from codes_redeemed where code=? limit 1")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, code);

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return false;
        }).completeOnTimeout(false, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    public int getCodeLimit(final String code, final UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select redeem_limit from codes_redeemed where code=? and player_uuid=? limit 1")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, code);
                statement.setString(2, uuid.toString());

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? resultSet.getInt("redeem_limit") : -1;
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return -1;
        }).completeOnTimeout(-1, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    public void incrementCodeLimit(final String code, final UUID uuid) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("update codes_redeemed set redeem_limit = redeem_limit+1 where code=? and player_uuid=?")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, code);
                statement.setString(2, uuid.toString());

                statement.executeUpdate();
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }
        });
    }

    @Override
    public int countRedeemedCodes(final UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection connection = this.source.getConnection(); final PreparedStatement statement =
                    connection.prepareStatement("select count(*) from codes_redeemed where player_uuid=?")) {
                statement.setQueryTimeout(queryTimeout());

                statement.setString(1, uuid.toString());

                try (final ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? resultSet.getInt(1) : 0;
                }
            } catch (final SQLException exception) {
                exception.printStackTrace();
            }

            return -1;
        }).completeOnTimeout(-1, timeout(), TimeUnit.SECONDS).join();
    }

    @Override
    @NullUnmarked
    public Connection getConnection() throws SQLException {
        if (this.source.isClosed()) {
            throw new FusionException("Failed to get connection from pool. (Source returned closed)");
        }

        return this.source.getConnection();
    }

    @Override
    public boolean tableExists(@NonNull final String table) {
        try (final ResultSet resultSet = getConnection().getMetaData().getTables(
                null,
                null,
                table,
                null
        )) {
            return resultSet.next();
        } catch (SQLException exception) {
            this.fusion.log(true, Level.error, "<red>An error has occurred with the reason <gold>%s</gold> while checking if a table exists!", exception.getMessage());

            return false;
        }
    }
}