package com.example.mb_0412;

import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.emitter.Emitter;

public class SocketManager {
    private static final String TAG = "SocketManager";
    private static Socket socket;

    // TODO: thay URL socket theo API sinh viên nếu khác
    private static final String SOCKET_URL = "http://app.iotstar.vn:8081/";

    public static synchronized void init() {
        if (socket != null) return;
        try {
            IO.Options opts = IO.Options.builder()
                    .setForceNew(false)
                    .setReconnection(true)
                    .setReconnectionAttempts(5)
                    .setReconnectionDelay(1000)
                    .build();
            socket = IO.socket(SOCKET_URL, opts);
            socket.on(Socket.EVENT_CONNECT, args -> Log.d(TAG, "Socket connected"));
            socket.on(Socket.EVENT_DISCONNECT, args -> Log.d(TAG, "Socket disconnected"));
            socket.on(Socket.EVENT_CONNECT_ERROR, args -> Log.e(TAG, "Socket connect error: " + args[0]));
            socket.on("profile_updated", new Emitter.Listener() {
                @Override
                public void call(Object... args) {
                    // Lắng nghe sự kiện cập nhật profile từ server
                    if (args.length > 0 && args[0] instanceof JSONObject) {
                        JSONObject data = (JSONObject) args[0];
                        Log.d(TAG, "profile_updated: " + data.toString());
                    }
                }
            });
            socket.connect();
        } catch (Exception e) {
            Log.e(TAG, "Socket init error", e);
        }
    }

    public static void emitProfileUpdate(String userId, String name, String email, String avatarUrl) {
        if (socket == null || !socket.connected()) return;
        JSONObject payload = new JSONObject();
        try {
            payload.put("id", userId);
            payload.put("name", name);
            payload.put("email", email);
            payload.put("avatar", avatarUrl);
        } catch (JSONException e) {
            Log.e(TAG, "emit payload error", e);
        }
        socket.emit("profile_update", payload);
    }

    public static void close() {
        if (socket != null) {
            socket.disconnect();
            socket.close();
            socket = null;
        }
    }
}

