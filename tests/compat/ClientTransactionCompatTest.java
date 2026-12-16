import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import top.niunaijun.blackbox.utils.compat.ClientTransactionCompat;

/** JVM layout regression tests, not a replacement for Android device tests. */
public final class ClientTransactionCompatTest {
    private static int passed;

    private static class LegacyTransaction {
        private final List<?> mActivityCallbacks;
        private final Object mActivityToken;

        LegacyTransaction(List<?> callbacks, Object token) {
            mActivityCallbacks = callbacks;
            mActivityToken = token;
        }
    }

    private static class BundledTransaction extends LegacyTransaction {
        private final List<?> mTransactionItems;

        BundledTransaction(List<?> items, Object oldToken) {
            super(null, oldToken);
            mTransactionItems = items;
        }

        public List<?> getTransactionItems() {
            return mTransactionItems;
        }
    }

    private static class ItemBase {
        private final Object mActivityToken;

        ItemBase(Object token) {
            mActivityToken = token;
        }

        public Object getActivityToken() {
            return mActivityToken;
        }
    }

    private static class LaunchItem extends ItemBase {
        LaunchItem(Object token) {
            super(token);
        }
    }

    private static void check(String name, boolean result) {
        if (!result) {
            throw new AssertionError(name);
        }
        passed++;
        System.out.println("PASS " + name);
    }

    public static void main(String[] args) {
        Object firstToken = new Object();
        Object secondToken = new Object();
        Object legacyItem = new Object();
        LegacyTransaction legacy = new LegacyTransaction(Arrays.asList(legacyItem), firstToken);
        check("legacy callback list", ClientTransactionCompat.getTransactionItems(legacy).get(0) == legacyItem);
        check("legacy transaction token", ClientTransactionCompat.getActivityToken(legacy, legacyItem) == firstToken);

        LaunchItem first = new LaunchItem(firstToken);
        LaunchItem second = new LaunchItem(secondToken);
        BundledTransaction bundled = new BundledTransaction(Arrays.asList(first, second), firstToken);
        check("bundled items with null legacy callbacks", ClientTransactionCompat.getTransactionItems(bundled).size() == 2);
        check("first inherited item token", ClientTransactionCompat.getActivityToken(bundled, first) == firstToken);
        check("second item must not use first transaction token", ClientTransactionCompat.getActivityToken(bundled, second) == secondToken);

        Object fieldsOnly = new Object() {
            private final List<?> mTransactionItems = Arrays.asList(first);
        };
        Object fieldItem = new Object() {
            private final Object mActivityToken = secondToken;
        };
        check("field-only transaction", ClientTransactionCompat.getTransactionItems(fieldsOnly).get(0) == first);
        check("field-only item token", ClientTransactionCompat.getActivityToken(bundled, fieldItem) == secondToken);

        Object emptyModern = new LegacyTransaction(Arrays.asList(legacyItem), firstToken) {
            public List<?> getTransactionItems() {
                return Collections.emptyList();
            }
        };
        check("empty modern list falls back to legacy", ClientTransactionCompat.getTransactionItems(emptyModern).get(0) == legacyItem);
        check("lifecycle-only transaction", ClientTransactionCompat.getTransactionItems(new LegacyTransaction(null, firstToken)).isEmpty());
        check("null transaction", ClientTransactionCompat.getTransactionItems(null).isEmpty());
        check("unknown layout", ClientTransactionCompat.getTransactionItems(new Object()).isEmpty());
        check("missing token", ClientTransactionCompat.getActivityToken(new Object(), new Object()) == null);

        Object gettersOnly = new Object() {
            public List<?> getCallbacks() {
                return Arrays.asList(legacyItem);
            }

            public Object getActivityToken() {
                return secondToken;
            }
        };
        check("getter-only callbacks", ClientTransactionCompat.getTransactionItems(gettersOnly).get(0) == legacyItem);
        check("getter-only legacy token", ClientTransactionCompat.getActivityToken(gettersOnly, legacyItem) == secondToken);

        Object brokenGetter = new Object() {
            private final List<?> mTransactionItems = Arrays.asList(first);

            public List<?> getTransactionItems() {
                throw new IllegalStateException("vendor getter unavailable");
            }
        };
        check("throwing getter falls back to field", ClientTransactionCompat.getTransactionItems(brokenGetter).get(0) == first);
        System.out.println("Passed " + passed + " layout tests.");
    }
}
