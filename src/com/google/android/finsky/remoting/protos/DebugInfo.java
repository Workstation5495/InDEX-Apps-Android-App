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
public final class DebugInfo extends MessageMicro {
    private List<String> message_ = Collections.emptyList();
    private List<Timing> timing_ = Collections.emptyList();
    private int cachedSize = -1;

    public static final class Timing extends MessageMicro {
        private boolean hasName;
        private boolean hasTimeInMs;
        private String name_ = "";
        private double timeInMs_ = 0.0d;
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
            int iComputeStringSize = hasName() ? 0 + CodedOutputStreamMicro.computeStringSize(3, getName()) : 0;
            if (hasTimeInMs()) {
                iComputeStringSize += CodedOutputStreamMicro.computeDoubleSize(4, getTimeInMs());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public double getTimeInMs() {
            return this.timeInMs_;
        }

        public boolean hasName() {
            return this.hasName;
        }

        public boolean hasTimeInMs() {
            return this.hasTimeInMs;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Timing mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 26:
                        setName(codedInputStreamMicro.readString());
                        break;
                    case 33:
                        setTimeInMs(codedInputStreamMicro.readDouble());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public Timing setName(String str) {
            this.hasName = true;
            this.name_ = str;
            return this;
        }

        public Timing setTimeInMs(double d) {
            this.hasTimeInMs = true;
            this.timeInMs_ = d;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasName()) {
                codedOutputStreamMicro.writeString(3, getName());
            }
            if (hasTimeInMs()) {
                codedOutputStreamMicro.writeDouble(4, getTimeInMs());
            }
        }
    }

    public DebugInfo addMessage(String str) {
        if (str == null) {
            throw new NullPointerException();
        }
        if (this.message_.isEmpty()) {
            this.message_ = new ArrayList();
        }
        this.message_.add(str);
        return this;
    }

    public DebugInfo addTiming(Timing timing) {
        if (timing == null) {
            throw new NullPointerException();
        }
        if (this.timing_.isEmpty()) {
            this.timing_ = new ArrayList();
        }
        this.timing_.add(timing);
        return this;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public int getCachedSize() {
        if (this.cachedSize < 0) {
            getSerializedSize();
        }
        return this.cachedSize;
    }

    public List<String> getMessageList() {
        return this.message_;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public int getSerializedSize() {
        int iComputeStringSizeNoTag = 0;
        Iterator<String> it = getMessageList().iterator();
        while (it.hasNext()) {
            iComputeStringSizeNoTag += CodedOutputStreamMicro.computeStringSizeNoTag(it.next());
        }
        int size = 0 + iComputeStringSizeNoTag + (getMessageList().size() * 1);
        Iterator<Timing> it2 = getTimingList().iterator();
        while (it2.hasNext()) {
            size += CodedOutputStreamMicro.computeGroupSize(2, it2.next());
        }
        this.cachedSize = size;
        return size;
    }

    public List<Timing> getTimingList() {
        return this.timing_;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public DebugInfo mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
        while (true) {
            int tag = codedInputStreamMicro.readTag();
            switch (tag) {
                case 0:
                        return this;
                case 10:
                    addMessage(codedInputStreamMicro.readString());
                    break;
                case 19:
                    Timing timing = new Timing();
                    codedInputStreamMicro.readGroup(timing, 2);
                    addTiming(timing);
                    break;
                default:
                    if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                    break;
            }
        }
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
        Iterator<String> it = getMessageList().iterator();
        while (it.hasNext()) {
            codedOutputStreamMicro.writeString(1, it.next());
        }
        Iterator<Timing> it2 = getTimingList().iterator();
        while (it2.hasNext()) {
            codedOutputStreamMicro.writeGroup(2, it2.next());
        }
    }
}
