package us.crazycrew.crazyvouchers.api.registry;

import org.jspecify.annotations.NonNull;
import us.crazycrew.crazyvouchers.api.adapters.AbstractSenderAdapter;
import us.crazycrew.crazyvouchers.api.objects.interfaces.AbstractVoucherDetails;
import java.util.Optional;
import java.util.UUID;

public interface AbstractUserRegistry<C, S, AD extends AbstractVoucherDetails, A extends AbstractSenderAdapter<C, S, AD>> {

    Optional<A> getUser(@NonNull final UUID uuid);

    void loadVouchers(A adapter);

    A removeUser(@NonNull final UUID uuid);

    A addUser(@NonNull final S player);

    A getConsole();

    void init();

}