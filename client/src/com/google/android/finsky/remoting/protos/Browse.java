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
public final class Browse {

    public static final class BrowseLink extends MessageMicro {
        private boolean hasDataUrl;
        private boolean hasName;
        private String name_ = "";
        private String dataUrl_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getDataUrl() {
            return this.dataUrl_;
        }

        public String getName() {
            return this.name_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasName() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getName()) : 0;
            if (hasDataUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(3, getDataUrl());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasDataUrl() {
            return this.hasDataUrl;
        }

        public boolean hasName() {
            return this.hasName;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public BrowseLink mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setName(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        setDataUrl(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public BrowseLink setDataUrl(String str) {
            this.hasDataUrl = true;
            this.dataUrl_ = str;
            return this;
        }

        public BrowseLink setName(String str) {
            this.hasName = true;
            this.name_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasName()) {
                codedOutputStreamMicro.writeString(1, getName());
            }
            if (hasDataUrl()) {
                codedOutputStreamMicro.writeString(3, getDataUrl());
            }
        }
    }

    public static final class BrowseResponse extends MessageMicro {
        private boolean hasContentsUrl;
        private boolean hasPromoUrl;
        private String contentsUrl_ = "";
        private String promoUrl_ = "";
        private List<BrowseLink> category_ = Collections.emptyList();
        private List<BrowseLink> breadcrumb_ = Collections.emptyList();
        private int cachedSize = -1;

        public BrowseResponse addBreadcrumb(BrowseLink browseLink) {
            if (browseLink == null) {
                throw new NullPointerException();
            }
            if (this.breadcrumb_.isEmpty()) {
                this.breadcrumb_ = new ArrayList();
            }
            this.breadcrumb_.add(browseLink);
            return this;
        }

        public BrowseResponse addCategory(BrowseLink browseLink) {
            if (browseLink == null) {
                throw new NullPointerException();
            }
            if (this.category_.isEmpty()) {
                this.category_ = new ArrayList();
            }
            this.category_.add(browseLink);
            return this;
        }

        public List<BrowseLink> getBreadcrumbList() {
            return this.breadcrumb_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public List<BrowseLink> getCategoryList() {
            return this.category_;
        }

        public String getContentsUrl() {
            return this.contentsUrl_;
        }

        public String getPromoUrl() {
            return this.promoUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasContentsUrl() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getContentsUrl()) : 0;
            if (hasPromoUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getPromoUrl());
            }
            Iterator<BrowseLink> it = getCategoryList().iterator();
            while (it.hasNext()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(3, it.next());
            }
            Iterator<BrowseLink> it2 = getBreadcrumbList().iterator();
            while (it2.hasNext()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(4, it2.next());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasContentsUrl() {
            return this.hasContentsUrl;
        }

        public boolean hasPromoUrl() {
            return this.hasPromoUrl;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public BrowseResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setContentsUrl(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setPromoUrl(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        BrowseLink browseLink = new BrowseLink();
                        codedInputStreamMicro.readMessage(browseLink);
                        addCategory(browseLink);
                        break;
                    case 34:
                        BrowseLink browseLink2 = new BrowseLink();
                        codedInputStreamMicro.readMessage(browseLink2);
                        addBreadcrumb(browseLink2);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public BrowseResponse setContentsUrl(String str) {
            this.hasContentsUrl = true;
            this.contentsUrl_ = str;
            return this;
        }

        public BrowseResponse setPromoUrl(String str) {
            this.hasPromoUrl = true;
            this.promoUrl_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasContentsUrl()) {
                codedOutputStreamMicro.writeString(1, getContentsUrl());
            }
            if (hasPromoUrl()) {
                codedOutputStreamMicro.writeString(2, getPromoUrl());
            }
            Iterator<BrowseLink> it = getCategoryList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(3, it.next());
            }
            Iterator<BrowseLink> it2 = getBreadcrumbList().iterator();
            while (it2.hasNext()) {
                codedOutputStreamMicro.writeMessage(4, it2.next());
            }
        }
    }

    private Browse() {
    }
}
