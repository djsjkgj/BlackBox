package top.niunaijun.blackbox.utils.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * Reads both legacy activity callbacks and the newer bundled transaction layout.
 * Keep this class independent of Android so the layout fallbacks can be tested on the JVM.
 */
public final class ClientTransactionCompat {
    private ClientTransactionCompat() {
    }

    public static List<?> getTransactionItems(Object transaction) {
        Object items = invokeGetter(transaction, "getTransactionItems");
        if (!(items instanceof List)) {
            items = readField(transaction, "mTransactionItems");
        }
        if (items instanceof List && !((List<?>) items).isEmpty()) {
            return (List<?>) items;
        }
        // Android 9-14 and vendor implementations may only populate callbacks.
        Object callbacks = readField(transaction, "mActivityCallbacks");
        if (!(callbacks instanceof List)) {
            callbacks = invokeGetter(transaction, "getCallbacks");
        }
        return callbacks instanceof List ? (List<?>) callbacks : Collections.emptyList();
    }

    public static Object getActivityToken(Object transaction, Object item) {
        // A bundled transaction can contain items belonging to DIFFERENT activities.
        Object token = invokeGetter(item, "getActivityToken");
        if (token == null) {
            token = readField(item, "mActivityToken");
        }
        if (token == null) {
            token = readField(transaction, "mActivityToken");
        }
        if (token == null) {
            token = invokeGetter(transaction, "getActivityToken");
        }
        return token;
    }

    private static Object invokeGetter(Object target, String name) {
        if (target == null) {
            return null;
        }
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod(name);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) {
                // Token accessors can be inherited from a transaction-item superclass.
            } catch (ReflectiveOperationException | SecurityException e) {
                return null;
            }
        }
        return null;
    }

    private static Object readField(Object target, String name) {
        if (target == null) {
            return null;
        }
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                // Field ownership differs between Android releases.
            } catch (ReflectiveOperationException | SecurityException e) {
                return null;
            }
        }
        return null;
    }
}
