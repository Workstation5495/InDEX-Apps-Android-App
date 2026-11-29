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
public final class Details {

    public static final class BulkDetailsEntry extends MessageMicro {
        private boolean hasDoc;
        private DocumentV2.DocV2 doc_ = null;
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public DocumentV2.DocV2 getDoc() {
            return this.doc_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeMessageSize = hasDoc() ? 0 + CodedOutputStreamMicro.computeMessageSize(1, getDoc()) : 0;
            this.cachedSize = iComputeMessageSize;
            return iComputeMessageSize;
        }

        public boolean hasDoc() {
            return this.hasDoc;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public BulkDetailsEntry mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        DocumentV2.DocV2 docV2 = new DocumentV2.DocV2();
                        codedInputStreamMicro.readMessage(docV2);
                        setDoc(docV2);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public BulkDetailsEntry setDoc(DocumentV2.DocV2 docV2) {
            if (docV2 == null) {
                throw new NullPointerException();
            }
            this.hasDoc = true;
            this.doc_ = docV2;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasDoc()) {
                codedOutputStreamMicro.writeMessage(1, getDoc());
            }
        }
    }

    public static final class BulkDetailsResponse extends MessageMicro {
        private List<BulkDetailsEntry> entry_ = Collections.emptyList();
        private int cachedSize = -1;

        public BulkDetailsResponse addEntry(BulkDetailsEntry bulkDetailsEntry) {
            if (bulkDetailsEntry == null) {
                throw new NullPointerException();
            }
            if (this.entry_.isEmpty()) {
                this.entry_ = new ArrayList();
            }
            this.entry_.add(bulkDetailsEntry);
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public List<BulkDetailsEntry> getEntryList() {
            return this.entry_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeMessageSize = 0;
            Iterator<BulkDetailsEntry> it = getEntryList().iterator();
            while (it.hasNext()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(1, it.next());
            }
            this.cachedSize = iComputeMessageSize;
            return iComputeMessageSize;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public BulkDetailsResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        BulkDetailsEntry bulkDetailsEntry = new BulkDetailsEntry();
                        codedInputStreamMicro.readMessage(bulkDetailsEntry);
                        addEntry(bulkDetailsEntry);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            Iterator<BulkDetailsEntry> it = getEntryList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(1, it.next());
            }
        }
    }

    public static final class DetailsResponse extends MessageMicro {
        private boolean hasAnalyticsCookie;
        private boolean hasDocV1;
        private boolean hasDocV2;
        private boolean hasUserReview;
        private DocumentV1.DocV1 docV1_ = null;
        private DocumentV2.DocV2 docV2_ = null;
        private String analyticsCookie_ = "";
        private Rev.Review userReview_ = null;
        private int cachedSize = -1;

        public String getAnalyticsCookie() {
            return this.analyticsCookie_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public DocumentV1.DocV1 getDocV1() {
            return this.docV1_;
        }

        public DocumentV2.DocV2 getDocV2() {
            return this.docV2_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeMessageSize = hasDocV1() ? 0 + CodedOutputStreamMicro.computeMessageSize(1, getDocV1()) : 0;
            if (hasAnalyticsCookie()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(2, getAnalyticsCookie());
            }
            if (hasUserReview()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(3, getUserReview());
            }
            if (hasDocV2()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(4, getDocV2());
            }
            this.cachedSize = iComputeMessageSize;
            return iComputeMessageSize;
        }

        public Rev.Review getUserReview() {
            return this.userReview_;
        }

        public boolean hasAnalyticsCookie() {
            return this.hasAnalyticsCookie;
        }

        public boolean hasDocV1() {
            return this.hasDocV1;
        }

        public boolean hasDocV2() {
            return this.hasDocV2;
        }

        public boolean hasUserReview() {
            return this.hasUserReview;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public DetailsResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        DocumentV1.DocV1 docV1 = new DocumentV1.DocV1();
                        codedInputStreamMicro.readMessage(docV1);
                        setDocV1(docV1);
                        break;
                    case 18:
                        setAnalyticsCookie(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        Rev.Review review = new Rev.Review();
                        codedInputStreamMicro.readMessage(review);
                        setUserReview(review);
                        break;
                    case 34:
                        DocumentV2.DocV2 docV2 = new DocumentV2.DocV2();
                        codedInputStreamMicro.readMessage(docV2);
                        setDocV2(docV2);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public DetailsResponse setAnalyticsCookie(String str) {
            this.hasAnalyticsCookie = true;
            this.analyticsCookie_ = str;
            return this;
        }

        public DetailsResponse setDocV1(DocumentV1.DocV1 docV1) {
            if (docV1 == null) {
                throw new NullPointerException();
            }
            this.hasDocV1 = true;
            this.docV1_ = docV1;
            return this;
        }

        public DetailsResponse setDocV2(DocumentV2.DocV2 docV2) {
            if (docV2 == null) {
                throw new NullPointerException();
            }
            this.hasDocV2 = true;
            this.docV2_ = docV2;
            return this;
        }

        public DetailsResponse setUserReview(Rev.Review review) {
            if (review == null) {
                throw new NullPointerException();
            }
            this.hasUserReview = true;
            this.userReview_ = review;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasDocV1()) {
                codedOutputStreamMicro.writeMessage(1, getDocV1());
            }
            if (hasAnalyticsCookie()) {
                codedOutputStreamMicro.writeString(2, getAnalyticsCookie());
            }
            if (hasUserReview()) {
                codedOutputStreamMicro.writeMessage(3, getUserReview());
            }
            if (hasDocV2()) {
                codedOutputStreamMicro.writeMessage(4, getDocV2());
            }
        }
    }

    private Details() {
    }
}
