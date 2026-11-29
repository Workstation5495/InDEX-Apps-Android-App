package com.google.android.finsky.remoting.protos;

import com.google.protobuf.micro.CodedInputStreamMicro;
import com.google.protobuf.micro.CodedOutputStreamMicro;
import com.google.protobuf.micro.MessageMicro;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class AndroidAppDelivery {

    public static final class AndroidAppDeliveryData extends MessageMicro {
        private boolean hasDownloadSize;
        private boolean hasDownloadUrl;
        private boolean hasForwardLocked;
        private boolean hasImmediateStartNeeded;
        private boolean hasPostInstallRefundWindowMillis;
        private boolean hasRefundTimeout;
        private boolean hasServerInitiated;
        private boolean hasSignature;
        private long downloadSize_ = 0;
        private String signature_ = "";
        private String downloadUrl_ = "";
        private List<AppFileMetadata> additionalFile_ = Collections.emptyList();
        private List<HttpCookie> downloadAuthCookie_ = Collections.emptyList();
        private boolean forwardLocked_ = false;
        private long refundTimeout_ = 0;
        private long postInstallRefundWindowMillis_ = 0;
        private boolean serverInitiated_ = false;
        private boolean immediateStartNeeded_ = false;
        private int cachedSize = -1;

        public AndroidAppDeliveryData addAdditionalFile(AppFileMetadata appFileMetadata) {
            if (appFileMetadata == null) {
                throw new NullPointerException();
            }
            if (this.additionalFile_.isEmpty()) {
                this.additionalFile_ = new ArrayList();
            }
            this.additionalFile_.add(appFileMetadata);
            return this;
        }

        public AndroidAppDeliveryData addDownloadAuthCookie(HttpCookie httpCookie) {
            if (httpCookie == null) {
                throw new NullPointerException();
            }
            if (this.downloadAuthCookie_.isEmpty()) {
                this.downloadAuthCookie_ = new ArrayList();
            }
            this.downloadAuthCookie_.add(httpCookie);
            return this;
        }

        public List<AppFileMetadata> getAdditionalFileList() {
            return this.additionalFile_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public List<HttpCookie> getDownloadAuthCookieList() {
            return this.downloadAuthCookie_;
        }

        public long getDownloadSize() {
            return this.downloadSize_;
        }

        public String getDownloadUrl() {
            return this.downloadUrl_;
        }

        public boolean getForwardLocked() {
            return this.forwardLocked_;
        }

        public boolean getImmediateStartNeeded() {
            return this.immediateStartNeeded_;
        }

        public long getPostInstallRefundWindowMillis() {
            return this.postInstallRefundWindowMillis_;
        }

        public long getRefundTimeout() {
            return this.refundTimeout_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt64Size = hasDownloadSize() ? 0 + CodedOutputStreamMicro.computeInt64Size(1, getDownloadSize()) : 0;
            if (hasSignature()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeStringSize(2, getSignature());
            }
            if (hasDownloadUrl()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeStringSize(3, getDownloadUrl());
            }
            Iterator<AppFileMetadata> it = getAdditionalFileList().iterator();
            while (it.hasNext()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeMessageSize(4, it.next());
            }
            Iterator<HttpCookie> it2 = getDownloadAuthCookieList().iterator();
            while (it2.hasNext()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeMessageSize(5, it2.next());
            }
            if (hasForwardLocked()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeBoolSize(6, getForwardLocked());
            }
            if (hasRefundTimeout()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeInt64Size(7, getRefundTimeout());
            }
            if (hasServerInitiated()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeBoolSize(8, getServerInitiated());
            }
            if (hasPostInstallRefundWindowMillis()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeInt64Size(9, getPostInstallRefundWindowMillis());
            }
            if (hasImmediateStartNeeded()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeBoolSize(10, getImmediateStartNeeded());
            }
            this.cachedSize = iComputeInt64Size;
            return iComputeInt64Size;
        }

        public boolean getServerInitiated() {
            return this.serverInitiated_;
        }

        public String getSignature() {
            return this.signature_;
        }

        public boolean hasDownloadSize() {
            return this.hasDownloadSize;
        }

        public boolean hasDownloadUrl() {
            return this.hasDownloadUrl;
        }

        public boolean hasForwardLocked() {
            return this.hasForwardLocked;
        }

        public boolean hasImmediateStartNeeded() {
            return this.hasImmediateStartNeeded;
        }

        public boolean hasPostInstallRefundWindowMillis() {
            return this.hasPostInstallRefundWindowMillis;
        }

        public boolean hasRefundTimeout() {
            return this.hasRefundTimeout;
        }

        public boolean hasServerInitiated() {
            return this.hasServerInitiated;
        }

        public boolean hasSignature() {
            return this.hasSignature;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public AndroidAppDeliveryData mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setDownloadSize(codedInputStreamMicro.readInt64());
                        break;
                    case 18:
                        setSignature(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        setDownloadUrl(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        AppFileMetadata appFileMetadata = new AppFileMetadata();
                        codedInputStreamMicro.readMessage(appFileMetadata);
                        addAdditionalFile(appFileMetadata);
                        break;
                    case 42:
                        HttpCookie httpCookie = new HttpCookie();
                        codedInputStreamMicro.readMessage(httpCookie);
                        addDownloadAuthCookie(httpCookie);
                        break;
                    case 48:
                        setForwardLocked(codedInputStreamMicro.readBool());
                        break;
                    case 56:
                        setRefundTimeout(codedInputStreamMicro.readInt64());
                        break;
                    case 64:
                        setServerInitiated(codedInputStreamMicro.readBool());
                        break;
                    case 72:
                        setPostInstallRefundWindowMillis(codedInputStreamMicro.readInt64());
                        break;
                    case 80:
                        setImmediateStartNeeded(codedInputStreamMicro.readBool());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public AndroidAppDeliveryData setDownloadSize(long j) {
            this.hasDownloadSize = true;
            this.downloadSize_ = j;
            return this;
        }

        public AndroidAppDeliveryData setDownloadUrl(String str) {
            this.hasDownloadUrl = true;
            this.downloadUrl_ = str;
            return this;
        }

        public AndroidAppDeliveryData setForwardLocked(boolean z) {
            this.hasForwardLocked = true;
            this.forwardLocked_ = z;
            return this;
        }

        public AndroidAppDeliveryData setImmediateStartNeeded(boolean z) {
            this.hasImmediateStartNeeded = true;
            this.immediateStartNeeded_ = z;
            return this;
        }

        public AndroidAppDeliveryData setPostInstallRefundWindowMillis(long j) {
            this.hasPostInstallRefundWindowMillis = true;
            this.postInstallRefundWindowMillis_ = j;
            return this;
        }

        public AndroidAppDeliveryData setRefundTimeout(long j) {
            this.hasRefundTimeout = true;
            this.refundTimeout_ = j;
            return this;
        }

        public AndroidAppDeliveryData setServerInitiated(boolean z) {
            this.hasServerInitiated = true;
            this.serverInitiated_ = z;
            return this;
        }

        public AndroidAppDeliveryData setSignature(String str) {
            this.hasSignature = true;
            this.signature_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasDownloadSize()) {
                codedOutputStreamMicro.writeInt64(1, getDownloadSize());
            }
            if (hasSignature()) {
                codedOutputStreamMicro.writeString(2, getSignature());
            }
            if (hasDownloadUrl()) {
                codedOutputStreamMicro.writeString(3, getDownloadUrl());
            }
            Iterator<AppFileMetadata> it = getAdditionalFileList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(4, it.next());
            }
            Iterator<HttpCookie> it2 = getDownloadAuthCookieList().iterator();
            while (it2.hasNext()) {
                codedOutputStreamMicro.writeMessage(5, it2.next());
            }
            if (hasForwardLocked()) {
                codedOutputStreamMicro.writeBool(6, getForwardLocked());
            }
            if (hasRefundTimeout()) {
                codedOutputStreamMicro.writeInt64(7, getRefundTimeout());
            }
            if (hasServerInitiated()) {
                codedOutputStreamMicro.writeBool(8, getServerInitiated());
            }
            if (hasPostInstallRefundWindowMillis()) {
                codedOutputStreamMicro.writeInt64(9, getPostInstallRefundWindowMillis());
            }
            if (hasImmediateStartNeeded()) {
                codedOutputStreamMicro.writeBool(10, getImmediateStartNeeded());
            }
        }
    }

    public static final class AppFileMetadata extends MessageMicro {
        private boolean hasDownloadUrl;
        private boolean hasFileType;
        private boolean hasSize;
        private boolean hasVersionCode;
        private int fileType_ = 0;
        private int versionCode_ = 0;
        private long size_ = 0;
        private String downloadUrl_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getDownloadUrl() {
            return this.downloadUrl_;
        }

        public int getFileType() {
            return this.fileType_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt32Size = hasFileType() ? 0 + CodedOutputStreamMicro.computeInt32Size(1, getFileType()) : 0;
            if (hasVersionCode()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeInt32Size(2, getVersionCode());
            }
            if (hasSize()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeInt64Size(3, getSize());
            }
            if (hasDownloadUrl()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(4, getDownloadUrl());
            }
            this.cachedSize = iComputeInt32Size;
            return iComputeInt32Size;
        }

        public long getSize() {
            return this.size_;
        }

        public int getVersionCode() {
            return this.versionCode_;
        }

        public boolean hasDownloadUrl() {
            return this.hasDownloadUrl;
        }

        public boolean hasFileType() {
            return this.hasFileType;
        }

        public boolean hasSize() {
            return this.hasSize;
        }

        public boolean hasVersionCode() {
            return this.hasVersionCode;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public AppFileMetadata mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setFileType(codedInputStreamMicro.readInt32());
                        break;
                    case 16:
                        setVersionCode(codedInputStreamMicro.readInt32());
                        break;
                    case 24:
                        setSize(codedInputStreamMicro.readInt64());
                        break;
                    case 34:
                        setDownloadUrl(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public AppFileMetadata setDownloadUrl(String str) {
            this.hasDownloadUrl = true;
            this.downloadUrl_ = str;
            return this;
        }

        public AppFileMetadata setFileType(int i) {
            this.hasFileType = true;
            this.fileType_ = i;
            return this;
        }

        public AppFileMetadata setSize(long j) {
            this.hasSize = true;
            this.size_ = j;
            return this;
        }

        public AppFileMetadata setVersionCode(int i) {
            this.hasVersionCode = true;
            this.versionCode_ = i;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasFileType()) {
                codedOutputStreamMicro.writeInt32(1, getFileType());
            }
            if (hasVersionCode()) {
                codedOutputStreamMicro.writeInt32(2, getVersionCode());
            }
            if (hasSize()) {
                codedOutputStreamMicro.writeInt64(3, getSize());
            }
            if (hasDownloadUrl()) {
                codedOutputStreamMicro.writeString(4, getDownloadUrl());
            }
        }
    }

    public static final class HttpCookie extends MessageMicro {
        private boolean hasName;
        private boolean hasValue;
        private String name_ = "";
        private String value_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getName() {
            return this.name_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasName() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getName()) : 0;
            if (hasValue()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getValue());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public String getValue() {
            return this.value_;
        }

        public boolean hasName() {
            return this.hasName;
        }

        public boolean hasValue() {
            return this.hasValue;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public HttpCookie mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setName(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setValue(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public HttpCookie setName(String str) {
            this.hasName = true;
            this.name_ = str;
            return this;
        }

        public HttpCookie setValue(String str) {
            this.hasValue = true;
            this.value_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasName()) {
                codedOutputStreamMicro.writeString(1, getName());
            }
            if (hasValue()) {
                codedOutputStreamMicro.writeString(2, getValue());
            }
        }
    }

    private AndroidAppDelivery() {
    }
}
