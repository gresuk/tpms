package com.wow.dudu.commonBridge;
import com.wow.dudu.commonBridge.DuduBridgeCallback;
import com.wow.dudu.commonBridge.warp.Response;

interface DuduBridgeInterface {
    Response action(String message);
    void setCallback(DuduBridgeCallback callback);
}