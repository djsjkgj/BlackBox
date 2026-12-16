package android.app;

import android.os.IInterface;

/**
 * Compile-time stub for the hidden framework type added in Android 17.
 * The boot classpath supplies the real class on device; this exists so
 * {@code IServiceConnection.connected} can be declared with the new signature.
 */
public interface IBinderSession extends IInterface {
}
