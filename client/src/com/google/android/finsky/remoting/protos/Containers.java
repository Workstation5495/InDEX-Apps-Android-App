package com.google.android.finsky.remoting.protos;

import com.google.protobuf.micro.CodedInputStreamMicro;
import com.google.protobuf.micro.CodedOutputStreamMicro;
import com.google.protobuf.micro.MessageMicro;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class Containers {

    public static final class ContainerMetadata extends MessageMicro {
        private boolean hasAnalyticsCookie;
        private boolean hasBrowseUrl;
        private boolean hasEstimatedResults;
        private boolean hasNextPageUrl;
        private boolean hasOrdered;
        private boolean hasRelevance;
        private String browseUrl_ = "";
        private String nextPageUrl_ = "";
        private double relevance_ = 0.0d;
        private long estimatedResults_ = 0;
        private String analyticsCookie_ = "";
        private boolean ordered_ = false;
        private int cachedSize = -1;

        public String getAnalyticsCookie() {
            return this.analyticsCookie_;
        }

        public String getBrowseUrl() {
            return this.browseUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public long getEstimatedResults() {
            return this.estimatedResults_;
        }

        public String getNextPageUrl() {
            return this.nextPageUrl_;
        }

        public boolean getOrdered() {
            return this.ordered_;
        }

        public double getRelevance() {
            return this.relevance_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasBrowseUrl() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getBrowseUrl()) : 0;
            if (hasNextPageUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getNextPageUrl());
            }
            if (hasRelevance()) {
                iComputeStringSize += CodedOutputStreamMicro.computeDoubleSize(3, getRelevance());
            }
            if (hasEstimatedResults()) {
                iComputeStringSize += CodedOutputStreamMicro.computeInt64Size(4, getEstimatedResults());
            }
            if (hasAnalyticsCookie()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(5, getAnalyticsCookie());
            }
            if (hasOrdered()) {
                iComputeStringSize += CodedOutputStreamMicro.computeBoolSize(6, getOrdered());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasAnalyticsCookie() {
            return this.hasAnalyticsCookie;
        }

        public boolean hasBrowseUrl() {
            return this.hasBrowseUrl;
        }

        public boolean hasEstimatedResults() {
            return this.hasEstimatedResults;
        }

        public boolean hasNextPageUrl() {
            return this.hasNextPageUrl;
        }

        public boolean hasOrdered() {
            return this.hasOrdered;
        }

        public boolean hasRelevance() {
            return this.hasRelevance;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public ContainerMetadata mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setBrowseUrl(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setNextPageUrl(codedInputStreamMicro.readString());
                        break;
                    case 25:
                        setRelevance(codedInputStreamMicro.readDouble());
                        break;
                    case 32:
                        setEstimatedResults(codedInputStreamMicro.readInt64());
                        break;
                    case 42:
                        setAnalyticsCookie(codedInputStreamMicro.readString());
                        break;
                    case 48:
                        setOrdered(codedInputStreamMicro.readBool());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public ContainerMetadata setAnalyticsCookie(String str) {
            this.hasAnalyticsCookie = true;
            this.analyticsCookie_ = str;
            return this;
        }

        public ContainerMetadata setBrowseUrl(String str) {
            this.hasBrowseUrl = true;
            this.browseUrl_ = str;
            return this;
        }

        public ContainerMetadata setEstimatedResults(long j) {
            this.hasEstimatedResults = true;
            this.estimatedResults_ = j;
            return this;
        }

        public ContainerMetadata setNextPageUrl(String str) {
            this.hasNextPageUrl = true;
            this.nextPageUrl_ = str;
            return this;
        }

        public ContainerMetadata setOrdered(boolean z) {
            this.hasOrdered = true;
            this.ordered_ = z;
            return this;
        }

        public ContainerMetadata setRelevance(double d) {
            this.hasRelevance = true;
            this.relevance_ = d;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasBrowseUrl()) {
                codedOutputStreamMicro.writeString(1, getBrowseUrl());
            }
            if (hasNextPageUrl()) {
                codedOutputStreamMicro.writeString(2, getNextPageUrl());
            }
            if (hasRelevance()) {
                codedOutputStreamMicro.writeDouble(3, getRelevance());
            }
            if (hasEstimatedResults()) {
                codedOutputStreamMicro.writeInt64(4, getEstimatedResults());
            }
            if (hasAnalyticsCookie()) {
                codedOutputStreamMicro.writeString(5, getAnalyticsCookie());
            }
            if (hasOrdered()) {
                codedOutputStreamMicro.writeBool(6, getOrdered());
            }
        }
    }

    private Containers() {
    }
}
