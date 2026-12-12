package rikka.shizuku;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;

import androidx.annotation.Nullable;

import java.util.HashSet;
import java.util.Set;

import moe.shizuku.server.IShizukuServiceConnection;

class ShizukuServiceConnection extends IShizukuServiceConnection.Stub {

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private final Set<ServiceConnection> connections = new HashSet<>();
    private final ComponentName componentName;
    private IBinder binder;
    private final IBinder.DeathRecipient deathRecipient = this::died;

    public ShizukuServiceConnection(Shizuku.UserServiceArgs args) {
        this.componentName = args.componentName;
    }

    private boolean dead = false;

    public synchronized void addConnection(@Nullable ServiceConnection conn) {
        if (conn != null) {
            connections.add(conn);
        }
    }

    public synchronized void removeConnection(@Nullable ServiceConnection conn) {
        if (conn != null) {
            connections.remove(conn);
        }
    }

    public synchronized void clearConnections() {
        connections.clear();
    }

    @Override
    public void connected(IBinder binder) {
        final Set<ServiceConnection> snapshot;
        synchronized (this) {
            snapshot = new HashSet<>(connections);
            this.binder = binder;
        }
        MAIN_HANDLER.post(() -> {
            for (ServiceConnection conn : snapshot) {
                conn.onServiceConnected(componentName, binder);
            }
        });

        try {
            binder.linkToDeath(deathRecipient, 0);
        } catch (RemoteException ignored) {
        }
    }

    @Override
    public void died() {
        final Set<ServiceConnection> snapshot;
        final IBinder oldBinder;
        synchronized (this) {
            oldBinder = this.binder;
            this.binder = null;
            if (dead) return;
            dead = true;
            snapshot = new HashSet<>(connections);
            connections.clear();
        }
        if (oldBinder != null) {
            try {
                oldBinder.unlinkToDeath(deathRecipient, 0);
            } catch (Throwable ignored) {
            }
        }

        MAIN_HANDLER.post(() -> {
            for (ServiceConnection conn : snapshot) {
                conn.onServiceDisconnected(componentName);
            }
            ShizukuServiceConnections.remove(this);
        });
    }
}
