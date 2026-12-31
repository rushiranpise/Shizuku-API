package rikka.shizuku.server;

/** Tags are local to the package and Android user that own the service. */
final class UserServiceKey {
    private UserServiceKey() {}

    static String of(int uid, String packageName, String tag, String className) {
        return uid + ":" + packageName + ":" + (tag != null ? tag : className);
    }
}
