package com.neverlose.android.core.proxy.snell;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import com.neverlose.android.fmt.AbstractBean;
import com.neverlose.android.fmt.KryoConverters;

public class SnellBean extends AbstractBean {

    public static final Creator<SnellBean> CREATOR = new CREATOR<SnellBean>() {
        @NonNull
        @Override
        public SnellBean newInstance() {
            return new SnellBean();
        }

        @Override
        public SnellBean[] newArray(int size) {
            return new SnellBean[size];
        }
    };

    public Integer version;
    public String psk;
    public String userKey;
    public Boolean reuse;
    public String obfsMode;
    public String obfsHost;
    public String mode;

    @Override
    public void initializeDefaultValues() {
        if (serverPort == null) serverPort = 443;
        super.initializeDefaultValues();
        if (version == null) version = 4;
        if (psk == null) psk = "";
        if (userKey == null) userKey = "";
        if (reuse == null) reuse = false;
        if (obfsMode == null) obfsMode = "";
        if (obfsHost == null) obfsHost = "";
        if (mode == null) mode = "";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(0);
        super.serialize(output);
        output.writeInt(version);
        output.writeString(psk);
        output.writeString(userKey);
        output.writeBoolean(reuse);
        output.writeString(obfsMode);
        output.writeString(obfsHost);
        output.writeString(mode);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int dataVersion = input.readInt();
        super.deserialize(input);
        version = input.readInt();
        psk = input.readString();
        userKey = input.readString();
        reuse = input.readBoolean();
        obfsMode = input.readString();
        obfsHost = input.readString();
        mode = input.readString();
    }

    @NotNull
    @Override
    public SnellBean clone() {
        return KryoConverters.deserialize(new SnellBean(), KryoConverters.serialize(this));
    }
}
