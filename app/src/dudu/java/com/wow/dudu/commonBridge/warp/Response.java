package com.wow.dudu.commonBridge.warp;

import android.os.Parcel;
import android.os.Parcelable;

/** Parcelable response used by the DUDU Extension AIDL contract. */
public final class Response implements Parcelable {
    public static final int CODE_OK = 274;
    public static final int CODE_OK_WITH_PAYLOAD = 4370;
    public static final int CODE_ERROR = -3822;

    private int code;
    private String param;

    public Response() { this(0, ""); }
    public Response(int code, String param) {
        this.code = code;
        this.param = param == null ? "" : param;
    }
    private Response(Parcel in) {
        code = in.readInt();
        param = in.readString();
        if (param == null) param = "";
    }

    public static Response fail() { return fail(""); }
    public static Response fail(String message) { return new Response(CODE_ERROR, message); }
    public static Response ok() { return new Response(CODE_OK, ""); }
    public static Response ok(String payload) { return new Response(CODE_OK_WITH_PAYLOAD, payload); }

    public int getCode() { return code; }
    public String getParam() { return param; }
    public Response setCode(int value) { code = value; return this; }
    public Response setParam(String value) { param = value == null ? "" : value; return this; }

    @Override public int describeContents() { return 0; }
    @Override public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(code);
        dest.writeString(param);
    }

    public static final Parcelable.Creator<Response> CREATOR = new Parcelable.Creator<Response>() {
        @Override public Response createFromParcel(Parcel in) { return new Response(in); }
        @Override public Response[] newArray(int size) { return new Response[size]; }
    };
}