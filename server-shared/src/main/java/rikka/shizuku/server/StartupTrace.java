package rikka.shizuku.server;

import android.os.Process;
import android.os.SystemClock;
import android.util.Log;

/** Monotonic timestamps shared by the daemon and the user service processes. */
public final class StartupTrace {
    private StartupTrace() {}

    public static String stamp() {
        return " uptime=" + SystemClock.uptimeMillis() + " cpu=" + SystemClock.currentThreadTimeMillis()
                + " pid=" + Process.myPid() + " tid=" + Process.myTid();
    }

    public static void mark(String phase) {
        Log.i("ShizukuStartup", phase + stamp());
    }
}
