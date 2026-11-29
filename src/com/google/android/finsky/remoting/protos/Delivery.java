package com.google.android.finsky.remoting.protos;

import com.google.protobuf.micro.CodedInputStreamMicro;
import com.google.protobuf.micro.CodedOutputStreamMicro;
import com.google.protobuf.micro.MessageMicro;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class Delivery {

    public static final class DeliveryResponse extends MessageMicro {
        private boolean hasAppDeliveryData;
        private boolean hasStatus;
        private int status_ = 1;
        private AndroidAppDelivery.AndroidAppDeliveryData appDeliveryData_ = null;
        private int cachedSize = -1;

        public AndroidAppDelivery.AndroidAppDeliveryData getAppDeliveryData() {
            return this.appDeliveryData_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt32Size = hasStatus() ? 0 + CodedOutputStreamMicro.computeInt32Size(1, getStatus()) : 0;
            if (hasAppDeliveryData()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeMessageSize(2, getAppDeliveryData());
            }
            this.cachedSize = iComputeInt32Size;
            return iComputeInt32Size;
        }

        public int getStatus() {
            return this.status_;
        }

        public boolean hasAppDeliveryData() {
            return this.hasAppDeliveryData;
        }

        public boolean hasStatus() {
            return this.hasStatus;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public DeliveryResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setStatus(codedInputStreamMicro.readInt32());
                        break;
                    case 18:
                        AndroidAppDelivery.AndroidAppDeliveryData androidAppDeliveryData = new AndroidAppDelivery.AndroidAppDeliveryData();
                        codedInputStreamMicro.readMessage(androidAppDeliveryData);
                        setAppDeliveryData(androidAppDeliveryData);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public DeliveryResponse setAppDeliveryData(AndroidAppDelivery.AndroidAppDeliveryData androidAppDeliveryData) {
            if (androidAppDeliveryData == null) {
                throw new NullPointerException();
            }
            this.hasAppDeliveryData = true;
            this.appDeliveryData_ = androidAppDeliveryData;
            return this;
        }

        public DeliveryResponse setStatus(int i) {
            this.hasStatus = true;
            this.status_ = i;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasStatus()) {
                codedOutputStreamMicro.writeInt32(1, getStatus());
            }
            if (hasAppDeliveryData()) {
                codedOutputStreamMicro.writeMessage(2, getAppDeliveryData());
            }
        }
    }

    private Delivery() {
    }
}
