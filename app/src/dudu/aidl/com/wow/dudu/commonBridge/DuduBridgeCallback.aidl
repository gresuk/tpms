package com.wow.dudu.commonBridge;
import com.wow.dudu.commonBridge.warp.Response;

interface DuduBridgeCallback {
    Response notice(String message);
}