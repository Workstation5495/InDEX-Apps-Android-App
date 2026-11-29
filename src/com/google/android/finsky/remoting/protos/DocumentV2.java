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
public final class DocumentV2 {

    public static final class DocV2 extends MessageMicro {
        private boolean hasAggregateRating;
        private boolean hasAnnotations;
        private boolean hasAvailability;
        private boolean hasBackendDocid;
        private boolean hasBackendId;
        private boolean hasBackendUrl;
        private boolean hasContainerMetadata;
        private boolean hasCreator;
        private boolean hasDescriptionHtml;
        private boolean hasDetails;
        private boolean hasDetailsReusable;
        private boolean hasDetailsUrl;
        private boolean hasDocType;
        private boolean hasDocid;
        private boolean hasPurchaseDetailsUrl;
        private boolean hasReviewsUrl;
        private boolean hasShareUrl;
        private boolean hasTitle;
        private String docid_ = "";
        private String backendDocid_ = "";
        private int docType_ = 1;
        private int backendId_ = 0;
        private String title_ = "";
        private String creator_ = "";
        private String descriptionHtml_ = "";
        private List<Common.Offer> offer_ = Collections.emptyList();
        private FilterRules.Availability availability_ = null;
        private List<Doc.Image> image_ = Collections.emptyList();
        private List<DocV2> child_ = Collections.emptyList();
        private Containers.ContainerMetadata containerMetadata_ = null;
        private DocDetails.DocumentDetails details_ = null;
        private Rating.AggregateRating aggregateRating_ = null;
        private DocAnnotations.Annotations annotations_ = null;
        private String detailsUrl_ = "";
        private String shareUrl_ = "";
        private String reviewsUrl_ = "";
        private String backendUrl_ = "";
        private String purchaseDetailsUrl_ = "";
        private boolean detailsReusable_ = false;
        private int cachedSize = -1;

        public DocV2 addChild(DocV2 docV2) {
            if (docV2 == null) {
                throw new NullPointerException();
            }
            if (this.child_.isEmpty()) {
                this.child_ = new ArrayList();
            }
            this.child_.add(docV2);
            return this;
        }

        public DocV2 addImage(Doc.Image image) {
            if (image == null) {
                throw new NullPointerException();
            }
            if (this.image_.isEmpty()) {
                this.image_ = new ArrayList();
            }
            this.image_.add(image);
            return this;
        }

        public DocV2 addOffer(Common.Offer offer) {
            if (offer == null) {
                throw new NullPointerException();
            }
            if (this.offer_.isEmpty()) {
                this.offer_ = new ArrayList();
            }
            this.offer_.add(offer);
            return this;
        }

        public Rating.AggregateRating getAggregateRating() {
            return this.aggregateRating_;
        }

        public DocAnnotations.Annotations getAnnotations() {
            return this.annotations_;
        }

        public FilterRules.Availability getAvailability() {
            return this.availability_;
        }

        public String getBackendDocid() {
            return this.backendDocid_;
        }

        public int getBackendId() {
            return this.backendId_;
        }

        public String getBackendUrl() {
            return this.backendUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public int getChildCount() {
            return this.child_.size();
        }

        public List<DocV2> getChildList() {
            return this.child_;
        }

        public Containers.ContainerMetadata getContainerMetadata() {
            return this.containerMetadata_;
        }

        public String getCreator() {
            return this.creator_;
        }

        public String getDescriptionHtml() {
            return this.descriptionHtml_;
        }

        public DocDetails.DocumentDetails getDetails() {
            return this.details_;
        }

        public boolean getDetailsReusable() {
            return this.detailsReusable_;
        }

        public String getDetailsUrl() {
            return this.detailsUrl_;
        }

        public int getDocType() {
            return this.docType_;
        }

        public String getDocid() {
            return this.docid_;
        }

        public List<Doc.Image> getImageList() {
            return this.image_;
        }

        public List<Common.Offer> getOfferList() {
            return this.offer_;
        }

        public String getPurchaseDetailsUrl() {
            return this.purchaseDetailsUrl_;
        }

        public String getReviewsUrl() {
            return this.reviewsUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasDocid() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getDocid()) : 0;
            if (hasBackendDocid()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getBackendDocid());
            }
            if (hasDocType()) {
                iComputeStringSize += CodedOutputStreamMicro.computeInt32Size(3, getDocType());
            }
            if (hasBackendId()) {
                iComputeStringSize += CodedOutputStreamMicro.computeInt32Size(4, getBackendId());
            }
            if (hasTitle()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(5, getTitle());
            }
            if (hasCreator()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(6, getCreator());
            }
            if (hasDescriptionHtml()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(7, getDescriptionHtml());
            }
            Iterator<Common.Offer> it = getOfferList().iterator();
            while (it.hasNext()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(8, it.next());
            }
            if (hasAvailability()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(9, getAvailability());
            }
            Iterator<Doc.Image> it2 = getImageList().iterator();
            while (it2.hasNext()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(10, it2.next());
            }
            Iterator<DocV2> it3 = getChildList().iterator();
            while (it3.hasNext()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(11, it3.next());
            }
            if (hasContainerMetadata()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(12, getContainerMetadata());
            }
            if (hasDetails()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(13, getDetails());
            }
            if (hasAggregateRating()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(14, getAggregateRating());
            }
            if (hasAnnotations()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(15, getAnnotations());
            }
            if (hasDetailsUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(16, getDetailsUrl());
            }
            if (hasShareUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(17, getShareUrl());
            }
            if (hasReviewsUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(18, getReviewsUrl());
            }
            if (hasBackendUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(19, getBackendUrl());
            }
            if (hasPurchaseDetailsUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(20, getPurchaseDetailsUrl());
            }
            if (hasDetailsReusable()) {
                iComputeStringSize += CodedOutputStreamMicro.computeBoolSize(21, getDetailsReusable());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public String getShareUrl() {
            return this.shareUrl_;
        }

        public String getTitle() {
            return this.title_;
        }

        public boolean hasAggregateRating() {
            return this.hasAggregateRating;
        }

        public boolean hasAnnotations() {
            return this.hasAnnotations;
        }

        public boolean hasAvailability() {
            return this.hasAvailability;
        }

        public boolean hasBackendDocid() {
            return this.hasBackendDocid;
        }

        public boolean hasBackendId() {
            return this.hasBackendId;
        }

        public boolean hasBackendUrl() {
            return this.hasBackendUrl;
        }

        public boolean hasContainerMetadata() {
            return this.hasContainerMetadata;
        }

        public boolean hasCreator() {
            return this.hasCreator;
        }

        public boolean hasDescriptionHtml() {
            return this.hasDescriptionHtml;
        }

        public boolean hasDetails() {
            return this.hasDetails;
        }

        public boolean hasDetailsReusable() {
            return this.hasDetailsReusable;
        }

        public boolean hasDetailsUrl() {
            return this.hasDetailsUrl;
        }

        public boolean hasDocType() {
            return this.hasDocType;
        }

        public boolean hasDocid() {
            return this.hasDocid;
        }

        public boolean hasPurchaseDetailsUrl() {
            return this.hasPurchaseDetailsUrl;
        }

        public boolean hasReviewsUrl() {
            return this.hasReviewsUrl;
        }

        public boolean hasShareUrl() {
            return this.hasShareUrl;
        }

        public boolean hasTitle() {
            return this.hasTitle;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public DocV2 mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setDocid(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setBackendDocid(codedInputStreamMicro.readString());
                        break;
                    case 24:
                        setDocType(codedInputStreamMicro.readInt32());
                        break;
                    case 32:
                        setBackendId(codedInputStreamMicro.readInt32());
                        break;
                    case 42:
                        setTitle(codedInputStreamMicro.readString());
                        break;
                    case 50:
                        setCreator(codedInputStreamMicro.readString());
                        break;
                    case 58:
                        setDescriptionHtml(codedInputStreamMicro.readString());
                        break;
                    case 66:
                        Common.Offer offer = new Common.Offer();
                        codedInputStreamMicro.readMessage(offer);
                        addOffer(offer);
                        break;
                    case 74:
                        FilterRules.Availability availability = new FilterRules.Availability();
                        codedInputStreamMicro.readMessage(availability);
                        setAvailability(availability);
                        break;
                    case 82:
                        Doc.Image image = new Doc.Image();
                        codedInputStreamMicro.readMessage(image);
                        addImage(image);
                        break;
                    case 90:
                        DocV2 docV2 = new DocV2();
                        codedInputStreamMicro.readMessage(docV2);
                        addChild(docV2);
                        break;
                    case 98:
                        Containers.ContainerMetadata containerMetadata = new Containers.ContainerMetadata();
                        codedInputStreamMicro.readMessage(containerMetadata);
                        setContainerMetadata(containerMetadata);
                        break;
                    case 106:
                        DocDetails.DocumentDetails documentDetails = new DocDetails.DocumentDetails();
                        codedInputStreamMicro.readMessage(documentDetails);
                        setDetails(documentDetails);
                        break;
                    case 114:
                        Rating.AggregateRating aggregateRating = new Rating.AggregateRating();
                        codedInputStreamMicro.readMessage(aggregateRating);
                        setAggregateRating(aggregateRating);
                        break;
                    case 122:
                        DocAnnotations.Annotations annotations = new DocAnnotations.Annotations();
                        codedInputStreamMicro.readMessage(annotations);
                        setAnnotations(annotations);
                        break;
                    case 130:
                        setDetailsUrl(codedInputStreamMicro.readString());
                        break;
                    case 138:
                        setShareUrl(codedInputStreamMicro.readString());
                        break;
                    case 146:
                        setReviewsUrl(codedInputStreamMicro.readString());
                        break;
                    case 154:
                        setBackendUrl(codedInputStreamMicro.readString());
                        break;
                    case 162:
                        setPurchaseDetailsUrl(codedInputStreamMicro.readString());
                        break;
                    case 168:
                        setDetailsReusable(codedInputStreamMicro.readBool());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public DocV2 setAggregateRating(Rating.AggregateRating aggregateRating) {
            if (aggregateRating == null) {
                throw new NullPointerException();
            }
            this.hasAggregateRating = true;
            this.aggregateRating_ = aggregateRating;
            return this;
        }

        public DocV2 setAnnotations(DocAnnotations.Annotations annotations) {
            if (annotations == null) {
                throw new NullPointerException();
            }
            this.hasAnnotations = true;
            this.annotations_ = annotations;
            return this;
        }

        public DocV2 setAvailability(FilterRules.Availability availability) {
            if (availability == null) {
                throw new NullPointerException();
            }
            this.hasAvailability = true;
            this.availability_ = availability;
            return this;
        }

        public DocV2 setBackendDocid(String str) {
            this.hasBackendDocid = true;
            this.backendDocid_ = str;
            return this;
        }

        public DocV2 setBackendId(int i) {
            this.hasBackendId = true;
            this.backendId_ = i;
            return this;
        }

        public DocV2 setBackendUrl(String str) {
            this.hasBackendUrl = true;
            this.backendUrl_ = str;
            return this;
        }

        public DocV2 setContainerMetadata(Containers.ContainerMetadata containerMetadata) {
            if (containerMetadata == null) {
                throw new NullPointerException();
            }
            this.hasContainerMetadata = true;
            this.containerMetadata_ = containerMetadata;
            return this;
        }

        public DocV2 setCreator(String str) {
            this.hasCreator = true;
            this.creator_ = str;
            return this;
        }

        public DocV2 setDescriptionHtml(String str) {
            this.hasDescriptionHtml = true;
            this.descriptionHtml_ = str;
            return this;
        }

        public DocV2 setDetails(DocDetails.DocumentDetails documentDetails) {
            if (documentDetails == null) {
                throw new NullPointerException();
            }
            this.hasDetails = true;
            this.details_ = documentDetails;
            return this;
        }

        public DocV2 setDetailsReusable(boolean z) {
            this.hasDetailsReusable = true;
            this.detailsReusable_ = z;
            return this;
        }

        public DocV2 setDetailsUrl(String str) {
            this.hasDetailsUrl = true;
            this.detailsUrl_ = str;
            return this;
        }

        public DocV2 setDocType(int i) {
            this.hasDocType = true;
            this.docType_ = i;
            return this;
        }

        public DocV2 setDocid(String str) {
            this.hasDocid = true;
            this.docid_ = str;
            return this;
        }

        public DocV2 setPurchaseDetailsUrl(String str) {
            this.hasPurchaseDetailsUrl = true;
            this.purchaseDetailsUrl_ = str;
            return this;
        }

        public DocV2 setReviewsUrl(String str) {
            this.hasReviewsUrl = true;
            this.reviewsUrl_ = str;
            return this;
        }

        public DocV2 setShareUrl(String str) {
            this.hasShareUrl = true;
            this.shareUrl_ = str;
            return this;
        }

        public DocV2 setTitle(String str) {
            this.hasTitle = true;
            this.title_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasDocid()) {
                codedOutputStreamMicro.writeString(1, getDocid());
            }
            if (hasBackendDocid()) {
                codedOutputStreamMicro.writeString(2, getBackendDocid());
            }
            if (hasDocType()) {
                codedOutputStreamMicro.writeInt32(3, getDocType());
            }
            if (hasBackendId()) {
                codedOutputStreamMicro.writeInt32(4, getBackendId());
            }
            if (hasTitle()) {
                codedOutputStreamMicro.writeString(5, getTitle());
            }
            if (hasCreator()) {
                codedOutputStreamMicro.writeString(6, getCreator());
            }
            if (hasDescriptionHtml()) {
                codedOutputStreamMicro.writeString(7, getDescriptionHtml());
            }
            Iterator<Common.Offer> it = getOfferList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(8, it.next());
            }
            if (hasAvailability()) {
                codedOutputStreamMicro.writeMessage(9, getAvailability());
            }
            Iterator<Doc.Image> it2 = getImageList().iterator();
            while (it2.hasNext()) {
                codedOutputStreamMicro.writeMessage(10, it2.next());
            }
            Iterator<DocV2> it3 = getChildList().iterator();
            while (it3.hasNext()) {
                codedOutputStreamMicro.writeMessage(11, it3.next());
            }
            if (hasContainerMetadata()) {
                codedOutputStreamMicro.writeMessage(12, getContainerMetadata());
            }
            if (hasDetails()) {
                codedOutputStreamMicro.writeMessage(13, getDetails());
            }
            if (hasAggregateRating()) {
                codedOutputStreamMicro.writeMessage(14, getAggregateRating());
            }
            if (hasAnnotations()) {
                codedOutputStreamMicro.writeMessage(15, getAnnotations());
            }
            if (hasDetailsUrl()) {
                codedOutputStreamMicro.writeString(16, getDetailsUrl());
            }
            if (hasShareUrl()) {
                codedOutputStreamMicro.writeString(17, getShareUrl());
            }
            if (hasReviewsUrl()) {
                codedOutputStreamMicro.writeString(18, getReviewsUrl());
            }
            if (hasBackendUrl()) {
                codedOutputStreamMicro.writeString(19, getBackendUrl());
            }
            if (hasPurchaseDetailsUrl()) {
                codedOutputStreamMicro.writeString(20, getPurchaseDetailsUrl());
            }
            if (hasDetailsReusable()) {
                codedOutputStreamMicro.writeBool(21, getDetailsReusable());
            }
        }
    }

    private DocumentV2() {
    }
}
