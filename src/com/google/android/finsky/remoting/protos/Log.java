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
public final class Log {

    public static final class ClickLogEvent extends MessageMicro {
        private boolean hasEventTime;
        private boolean hasListId;
        private boolean hasReferrerListId;
        private boolean hasReferrerUrl;
        private boolean hasUrl;
        private long eventTime_ = 0;
        private String url_ = "";
        private String listId_ = "";
        private String referrerUrl_ = "";
        private String referrerListId_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public long getEventTime() {
            return this.eventTime_;
        }

        public String getListId() {
            return this.listId_;
        }

        public String getReferrerListId() {
            return this.referrerListId_;
        }

        public String getReferrerUrl() {
            return this.referrerUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt64Size = hasEventTime() ? 0 + CodedOutputStreamMicro.computeInt64Size(1, getEventTime()) : 0;
            if (hasUrl()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeStringSize(2, getUrl());
            }
            if (hasListId()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeStringSize(3, getListId());
            }
            if (hasReferrerUrl()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeStringSize(4, getReferrerUrl());
            }
            if (hasReferrerListId()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeStringSize(5, getReferrerListId());
            }
            this.cachedSize = iComputeInt64Size;
            return iComputeInt64Size;
        }

        public String getUrl() {
            return this.url_;
        }

        public boolean hasEventTime() {
            return this.hasEventTime;
        }

        public boolean hasListId() {
            return this.hasListId;
        }

        public boolean hasReferrerListId() {
            return this.hasReferrerListId;
        }

        public boolean hasReferrerUrl() {
            return this.hasReferrerUrl;
        }

        public boolean hasUrl() {
            return this.hasUrl;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public ClickLogEvent mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setEventTime(codedInputStreamMicro.readInt64());
                        break;
                    case 18:
                        setUrl(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        setListId(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        setReferrerUrl(codedInputStreamMicro.readString());
                        break;
                    case 42:
                        setReferrerListId(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public ClickLogEvent setEventTime(long j) {
            this.hasEventTime = true;
            this.eventTime_ = j;
            return this;
        }

        public ClickLogEvent setListId(String str) {
            this.hasListId = true;
            this.listId_ = str;
            return this;
        }

        public ClickLogEvent setReferrerListId(String str) {
            this.hasReferrerListId = true;
            this.referrerListId_ = str;
            return this;
        }

        public ClickLogEvent setReferrerUrl(String str) {
            this.hasReferrerUrl = true;
            this.referrerUrl_ = str;
            return this;
        }

        public ClickLogEvent setUrl(String str) {
            this.hasUrl = true;
            this.url_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasEventTime()) {
                codedOutputStreamMicro.writeInt64(1, getEventTime());
            }
            if (hasUrl()) {
                codedOutputStreamMicro.writeString(2, getUrl());
            }
            if (hasListId()) {
                codedOutputStreamMicro.writeString(3, getListId());
            }
            if (hasReferrerUrl()) {
                codedOutputStreamMicro.writeString(4, getReferrerUrl());
            }
            if (hasReferrerListId()) {
                codedOutputStreamMicro.writeString(5, getReferrerListId());
            }
        }
    }

    public static final class LogRequest extends MessageMicro {
        private List<ClickLogEvent> clickEvent_ = Collections.emptyList();
        private int cachedSize = -1;

        public LogRequest addClickEvent(ClickLogEvent clickLogEvent) {
            if (clickLogEvent == null) {
                throw new NullPointerException();
            }
            if (this.clickEvent_.isEmpty()) {
                this.clickEvent_ = new ArrayList();
            }
            this.clickEvent_.add(clickLogEvent);
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public List<ClickLogEvent> getClickEventList() {
            return this.clickEvent_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeMessageSize = 0;
            Iterator<ClickLogEvent> it = getClickEventList().iterator();
            while (it.hasNext()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(1, it.next());
            }
            this.cachedSize = iComputeMessageSize;
            return iComputeMessageSize;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public LogRequest mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        ClickLogEvent clickLogEvent = new ClickLogEvent();
                        codedInputStreamMicro.readMessage(clickLogEvent);
                        addClickEvent(clickLogEvent);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            Iterator<ClickLogEvent> it = getClickEventList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(1, it.next());
            }
        }
    }

    public static final class LogResponse extends MessageMicro {
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            this.cachedSize = 0;
            return 0;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public LogResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            int tag;
            do {
                tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    default:
                        break;
                }
            } while (parseUnknownField(codedInputStreamMicro, tag));
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
        }
    }

    private Log() {
    }
}
