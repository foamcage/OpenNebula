package dev.obliqa;

public class ObliqaBootstrapGuard {

    public static boolean bootstrapCompleted;

    public static synchronized void ensureBootstrapped() {
        if (!bootstrapCompleted) {
            bootstrapCompleted = (((-1218930066 ^ -1218929692) + -393) != 0);
        }
    }
}
