package kane.rebalance.assig.support;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Component
public class CorrelationIdSupplier implements Supplier<String> {

    private static final ThreadLocal<String> CONTEXT = new ThreadLocal<>();

    public static void set(String correlationId) {
        CONTEXT.set(correlationId);
    }

    public static void clear() {
        CONTEXT.remove();
    }

    @Override
    public String get() {
        return Optional.ofNullable(CONTEXT.get())
                .orElse(UUID.randomUUID().toString());
    }
}
