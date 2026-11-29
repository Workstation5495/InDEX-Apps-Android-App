package com.google.android.finsky.remoting.protos;

import com.google.protobuf.micro.CodedInputStreamMicro;
import com.google.protobuf.micro.CodedOutputStreamMicro;
import com.google.protobuf.micro.MessageMicro;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class ReviewResponse extends MessageMicro {
    private boolean hasGetResponse;
    private boolean hasNextPageUrl;
    private Rev.GetReviewsResponse getResponse_ = null;
    private String nextPageUrl_ = "";
    private int cachedSize = -1;

    @Override // com.google.protobuf.micro.MessageMicro
    public int getCachedSize() {
        if (this.cachedSize < 0) {
            getSerializedSize();
        }
        return this.cachedSize;
    }

    public Rev.GetReviewsResponse getGetResponse() {
        return this.getResponse_;
    }

    public String getNextPageUrl() {
        return this.nextPageUrl_;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public int getSerializedSize() {
        int iComputeMessageSize = hasGetResponse() ? 0 + CodedOutputStreamMicro.computeMessageSize(1, getGetResponse()) : 0;
        if (hasNextPageUrl()) {
            iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(2, getNextPageUrl());
        }
        this.cachedSize = iComputeMessageSize;
        return iComputeMessageSize;
    }

    public boolean hasGetResponse() {
        return this.hasGetResponse;
    }

    public boolean hasNextPageUrl() {
        return this.hasNextPageUrl;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public ReviewResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
        while (true) {
            int tag = codedInputStreamMicro.readTag();
            switch (tag) {
                case 0:
                        return this;
                case 10:
                    Rev.GetReviewsResponse getReviewsResponse = new Rev.GetReviewsResponse();
                    codedInputStreamMicro.readMessage(getReviewsResponse);
                    setGetResponse(getReviewsResponse);
                    break;
                case 18:
                    setNextPageUrl(codedInputStreamMicro.readString());
                    break;
                default:
                    if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                    break;
            }
        }
    }

    public ReviewResponse setGetResponse(Rev.GetReviewsResponse getReviewsResponse) {
        if (getReviewsResponse == null) {
            throw new NullPointerException();
        }
        this.hasGetResponse = true;
        this.getResponse_ = getReviewsResponse;
        return this;
    }

    public ReviewResponse setNextPageUrl(String str) {
        this.hasNextPageUrl = true;
        this.nextPageUrl_ = str;
        return this;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
        if (hasGetResponse()) {
            codedOutputStreamMicro.writeMessage(1, getGetResponse());
        }
        if (hasNextPageUrl()) {
            codedOutputStreamMicro.writeString(2, getNextPageUrl());
        }
    }
}
