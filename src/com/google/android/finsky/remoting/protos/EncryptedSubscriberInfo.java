package com.google.android.finsky.remoting.protos;

import com.google.protobuf.micro.CodedInputStreamMicro;
import com.google.protobuf.micro.CodedOutputStreamMicro;
import com.google.protobuf.micro.MessageMicro;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class EncryptedSubscriberInfo extends MessageMicro {
    private boolean hasCarrierKeyVersion;
    private boolean hasData;
    private boolean hasEncryptedKey;
    private boolean hasGoogleKeyVersion;
    private boolean hasInitVector;
    private boolean hasSignature;
    private String data_ = "";
    private String encryptedKey_ = "";
    private String signature_ = "";
    private String initVector_ = "";
    private int googleKeyVersion_ = 0;
    private int carrierKeyVersion_ = 0;
    private int cachedSize = -1;

    @Override // com.google.protobuf.micro.MessageMicro
    public int getCachedSize() {
        if (this.cachedSize < 0) {
            getSerializedSize();
        }
        return this.cachedSize;
    }

    public int getCarrierKeyVersion() {
        return this.carrierKeyVersion_;
    }

    public String getData() {
        return this.data_;
    }

    public String getEncryptedKey() {
        return this.encryptedKey_;
    }

    public int getGoogleKeyVersion() {
        return this.googleKeyVersion_;
    }

    public String getInitVector() {
        return this.initVector_;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public int getSerializedSize() {
        int iComputeStringSize = hasData() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getData()) : 0;
        if (hasEncryptedKey()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getEncryptedKey());
        }
        if (hasSignature()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(3, getSignature());
        }
        if (hasInitVector()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(4, getInitVector());
        }
        if (hasGoogleKeyVersion()) {
            iComputeStringSize += CodedOutputStreamMicro.computeInt32Size(5, getGoogleKeyVersion());
        }
        if (hasCarrierKeyVersion()) {
            iComputeStringSize += CodedOutputStreamMicro.computeInt32Size(6, getCarrierKeyVersion());
        }
        this.cachedSize = iComputeStringSize;
        return iComputeStringSize;
    }

    public String getSignature() {
        return this.signature_;
    }

    public boolean hasCarrierKeyVersion() {
        return this.hasCarrierKeyVersion;
    }

    public boolean hasData() {
        return this.hasData;
    }

    public boolean hasEncryptedKey() {
        return this.hasEncryptedKey;
    }

    public boolean hasGoogleKeyVersion() {
        return this.hasGoogleKeyVersion;
    }

    public boolean hasInitVector() {
        return this.hasInitVector;
    }

    public boolean hasSignature() {
        return this.hasSignature;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public EncryptedSubscriberInfo mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
        while (true) {
            int tag = codedInputStreamMicro.readTag();
            switch (tag) {
                case 0:
                        return this;
                case 10:
                    setData(codedInputStreamMicro.readString());
                    break;
                case 18:
                    setEncryptedKey(codedInputStreamMicro.readString());
                    break;
                case 26:
                    setSignature(codedInputStreamMicro.readString());
                    break;
                case 34:
                    setInitVector(codedInputStreamMicro.readString());
                    break;
                case 40:
                    setGoogleKeyVersion(codedInputStreamMicro.readInt32());
                    break;
                case 48:
                    setCarrierKeyVersion(codedInputStreamMicro.readInt32());
                    break;
                default:
                    if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                    break;
            }
        }
    }

    public EncryptedSubscriberInfo setCarrierKeyVersion(int i) {
        this.hasCarrierKeyVersion = true;
        this.carrierKeyVersion_ = i;
        return this;
    }

    public EncryptedSubscriberInfo setData(String str) {
        this.hasData = true;
        this.data_ = str;
        return this;
    }

    public EncryptedSubscriberInfo setEncryptedKey(String str) {
        this.hasEncryptedKey = true;
        this.encryptedKey_ = str;
        return this;
    }

    public EncryptedSubscriberInfo setGoogleKeyVersion(int i) {
        this.hasGoogleKeyVersion = true;
        this.googleKeyVersion_ = i;
        return this;
    }

    public EncryptedSubscriberInfo setInitVector(String str) {
        this.hasInitVector = true;
        this.initVector_ = str;
        return this;
    }

    public EncryptedSubscriberInfo setSignature(String str) {
        this.hasSignature = true;
        this.signature_ = str;
        return this;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
        if (hasData()) {
            codedOutputStreamMicro.writeString(1, getData());
        }
        if (hasEncryptedKey()) {
            codedOutputStreamMicro.writeString(2, getEncryptedKey());
        }
        if (hasSignature()) {
            codedOutputStreamMicro.writeString(3, getSignature());
        }
        if (hasInitVector()) {
            codedOutputStreamMicro.writeString(4, getInitVector());
        }
        if (hasGoogleKeyVersion()) {
            codedOutputStreamMicro.writeInt32(5, getGoogleKeyVersion());
        }
        if (hasCarrierKeyVersion()) {
            codedOutputStreamMicro.writeInt32(6, getCarrierKeyVersion());
        }
    }
}
