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
public final class DocAnnotations {

    public static final class Annotations extends MessageMicro {
        private boolean hasLink;
        private boolean hasPlusOneData;
        private boolean hasSectionBodyOfWork;
        private boolean hasSectionCoreContent;
        private boolean hasSectionCrossSell;
        private boolean hasSectionMoreBy;
        private boolean hasSectionRelated;
        private boolean hasSectionRelatedDocType;
        private boolean hasTemplate;
        private SectionMetadata sectionRelated_ = null;
        private SectionMetadata sectionRelatedDocType_ = null;
        private SectionMetadata sectionMoreBy_ = null;
        private SectionMetadata sectionBodyOfWork_ = null;
        private SectionMetadata sectionCoreContent_ = null;
        private SectionMetadata sectionCrossSell_ = null;
        private PlusOneData plusOneData_ = null;
        private List<Warning> warning_ = Collections.emptyList();
        private Link link_ = null;
        private Template template_ = null;
        private List<Badge> badgeForCreator_ = Collections.emptyList();
        private List<Badge> badgeForDoc_ = Collections.emptyList();
        private List<PromotedDoc> promotedDoc_ = Collections.emptyList();
        private int cachedSize = -1;

        public Annotations addBadgeForCreator(Badge badge) {
            if (badge == null) {
                throw new NullPointerException();
            }
            if (this.badgeForCreator_.isEmpty()) {
                this.badgeForCreator_ = new ArrayList();
            }
            this.badgeForCreator_.add(badge);
            return this;
        }

        public Annotations addBadgeForDoc(Badge badge) {
            if (badge == null) {
                throw new NullPointerException();
            }
            if (this.badgeForDoc_.isEmpty()) {
                this.badgeForDoc_ = new ArrayList();
            }
            this.badgeForDoc_.add(badge);
            return this;
        }

        public Annotations addPromotedDoc(PromotedDoc promotedDoc) {
            if (promotedDoc == null) {
                throw new NullPointerException();
            }
            if (this.promotedDoc_.isEmpty()) {
                this.promotedDoc_ = new ArrayList();
            }
            this.promotedDoc_.add(promotedDoc);
            return this;
        }

        public Annotations addWarning(Warning warning) {
            if (warning == null) {
                throw new NullPointerException();
            }
            if (this.warning_.isEmpty()) {
                this.warning_ = new ArrayList();
            }
            this.warning_.add(warning);
            return this;
        }

        public Badge getBadgeForCreator(int i) {
            return this.badgeForCreator_.get(i);
        }

        public int getBadgeForCreatorCount() {
            return this.badgeForCreator_.size();
        }

        public List<Badge> getBadgeForCreatorList() {
            return this.badgeForCreator_;
        }

        public Badge getBadgeForDoc(int i) {
            return this.badgeForDoc_.get(i);
        }

        public int getBadgeForDocCount() {
            return this.badgeForDoc_.size();
        }

        public List<Badge> getBadgeForDocList() {
            return this.badgeForDoc_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public Link getLink() {
            return this.link_;
        }

        public PlusOneData getPlusOneData() {
            return this.plusOneData_;
        }

        public List<PromotedDoc> getPromotedDocList() {
            return this.promotedDoc_;
        }

        public SectionMetadata getSectionBodyOfWork() {
            return this.sectionBodyOfWork_;
        }

        public SectionMetadata getSectionCoreContent() {
            return this.sectionCoreContent_;
        }

        public SectionMetadata getSectionCrossSell() {
            return this.sectionCrossSell_;
        }

        public SectionMetadata getSectionMoreBy() {
            return this.sectionMoreBy_;
        }

        public SectionMetadata getSectionRelated() {
            return this.sectionRelated_;
        }

        public SectionMetadata getSectionRelatedDocType() {
            return this.sectionRelatedDocType_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeMessageSize = hasSectionRelated() ? 0 + CodedOutputStreamMicro.computeMessageSize(1, getSectionRelated()) : 0;
            if (hasSectionMoreBy()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(2, getSectionMoreBy());
            }
            if (hasPlusOneData()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(3, getPlusOneData());
            }
            Iterator<Warning> it = getWarningList().iterator();
            while (it.hasNext()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(4, it.next());
            }
            if (hasSectionBodyOfWork()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(5, getSectionBodyOfWork());
            }
            if (hasSectionCoreContent()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(6, getSectionCoreContent());
            }
            if (hasTemplate()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(7, getTemplate());
            }
            Iterator<Badge> it2 = getBadgeForCreatorList().iterator();
            while (it2.hasNext()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(8, it2.next());
            }
            Iterator<Badge> it3 = getBadgeForDocList().iterator();
            while (it3.hasNext()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(9, it3.next());
            }
            if (hasLink()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(10, getLink());
            }
            if (hasSectionCrossSell()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(11, getSectionCrossSell());
            }
            if (hasSectionRelatedDocType()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(12, getSectionRelatedDocType());
            }
            Iterator<PromotedDoc> it4 = getPromotedDocList().iterator();
            while (it4.hasNext()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(13, it4.next());
            }
            this.cachedSize = iComputeMessageSize;
            return iComputeMessageSize;
        }

        public Template getTemplate() {
            return this.template_;
        }

        public int getWarningCount() {
            return this.warning_.size();
        }

        public List<Warning> getWarningList() {
            return this.warning_;
        }

        public boolean hasLink() {
            return this.hasLink;
        }

        public boolean hasPlusOneData() {
            return this.hasPlusOneData;
        }

        public boolean hasSectionBodyOfWork() {
            return this.hasSectionBodyOfWork;
        }

        public boolean hasSectionCoreContent() {
            return this.hasSectionCoreContent;
        }

        public boolean hasSectionCrossSell() {
            return this.hasSectionCrossSell;
        }

        public boolean hasSectionMoreBy() {
            return this.hasSectionMoreBy;
        }

        public boolean hasSectionRelated() {
            return this.hasSectionRelated;
        }

        public boolean hasSectionRelatedDocType() {
            return this.hasSectionRelatedDocType;
        }

        public boolean hasTemplate() {
            return this.hasTemplate;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Annotations mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        SectionMetadata sectionMetadata = new SectionMetadata();
                        codedInputStreamMicro.readMessage(sectionMetadata);
                        setSectionRelated(sectionMetadata);
                        break;
                    case 18:
                        SectionMetadata sectionMetadata2 = new SectionMetadata();
                        codedInputStreamMicro.readMessage(sectionMetadata2);
                        setSectionMoreBy(sectionMetadata2);
                        break;
                    case 26:
                        PlusOneData plusOneData = new PlusOneData();
                        codedInputStreamMicro.readMessage(plusOneData);
                        setPlusOneData(plusOneData);
                        break;
                    case 34:
                        Warning warning = new Warning();
                        codedInputStreamMicro.readMessage(warning);
                        addWarning(warning);
                        break;
                    case 42:
                        SectionMetadata sectionMetadata3 = new SectionMetadata();
                        codedInputStreamMicro.readMessage(sectionMetadata3);
                        setSectionBodyOfWork(sectionMetadata3);
                        break;
                    case 50:
                        SectionMetadata sectionMetadata4 = new SectionMetadata();
                        codedInputStreamMicro.readMessage(sectionMetadata4);
                        setSectionCoreContent(sectionMetadata4);
                        break;
                    case 58:
                        Template template = new Template();
                        codedInputStreamMicro.readMessage(template);
                        setTemplate(template);
                        break;
                    case 66:
                        Badge badge = new Badge();
                        codedInputStreamMicro.readMessage(badge);
                        addBadgeForCreator(badge);
                        break;
                    case 74:
                        Badge badge2 = new Badge();
                        codedInputStreamMicro.readMessage(badge2);
                        addBadgeForDoc(badge2);
                        break;
                    case 82:
                        Link link = new Link();
                        codedInputStreamMicro.readMessage(link);
                        setLink(link);
                        break;
                    case 90:
                        SectionMetadata sectionMetadata5 = new SectionMetadata();
                        codedInputStreamMicro.readMessage(sectionMetadata5);
                        setSectionCrossSell(sectionMetadata5);
                        break;
                    case 98:
                        SectionMetadata sectionMetadata6 = new SectionMetadata();
                        codedInputStreamMicro.readMessage(sectionMetadata6);
                        setSectionRelatedDocType(sectionMetadata6);
                        break;
                    case 106:
                        PromotedDoc promotedDoc = new PromotedDoc();
                        codedInputStreamMicro.readMessage(promotedDoc);
                        addPromotedDoc(promotedDoc);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public Annotations setLink(Link link) {
            if (link == null) {
                throw new NullPointerException();
            }
            this.hasLink = true;
            this.link_ = link;
            return this;
        }

        public Annotations setPlusOneData(PlusOneData plusOneData) {
            if (plusOneData == null) {
                throw new NullPointerException();
            }
            this.hasPlusOneData = true;
            this.plusOneData_ = plusOneData;
            return this;
        }

        public Annotations setSectionBodyOfWork(SectionMetadata sectionMetadata) {
            if (sectionMetadata == null) {
                throw new NullPointerException();
            }
            this.hasSectionBodyOfWork = true;
            this.sectionBodyOfWork_ = sectionMetadata;
            return this;
        }

        public Annotations setSectionCoreContent(SectionMetadata sectionMetadata) {
            if (sectionMetadata == null) {
                throw new NullPointerException();
            }
            this.hasSectionCoreContent = true;
            this.sectionCoreContent_ = sectionMetadata;
            return this;
        }

        public Annotations setSectionCrossSell(SectionMetadata sectionMetadata) {
            if (sectionMetadata == null) {
                throw new NullPointerException();
            }
            this.hasSectionCrossSell = true;
            this.sectionCrossSell_ = sectionMetadata;
            return this;
        }

        public Annotations setSectionMoreBy(SectionMetadata sectionMetadata) {
            if (sectionMetadata == null) {
                throw new NullPointerException();
            }
            this.hasSectionMoreBy = true;
            this.sectionMoreBy_ = sectionMetadata;
            return this;
        }

        public Annotations setSectionRelated(SectionMetadata sectionMetadata) {
            if (sectionMetadata == null) {
                throw new NullPointerException();
            }
            this.hasSectionRelated = true;
            this.sectionRelated_ = sectionMetadata;
            return this;
        }

        public Annotations setSectionRelatedDocType(SectionMetadata sectionMetadata) {
            if (sectionMetadata == null) {
                throw new NullPointerException();
            }
            this.hasSectionRelatedDocType = true;
            this.sectionRelatedDocType_ = sectionMetadata;
            return this;
        }

        public Annotations setTemplate(Template template) {
            if (template == null) {
                throw new NullPointerException();
            }
            this.hasTemplate = true;
            this.template_ = template;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasSectionRelated()) {
                codedOutputStreamMicro.writeMessage(1, getSectionRelated());
            }
            if (hasSectionMoreBy()) {
                codedOutputStreamMicro.writeMessage(2, getSectionMoreBy());
            }
            if (hasPlusOneData()) {
                codedOutputStreamMicro.writeMessage(3, getPlusOneData());
            }
            Iterator<Warning> it = getWarningList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(4, it.next());
            }
            if (hasSectionBodyOfWork()) {
                codedOutputStreamMicro.writeMessage(5, getSectionBodyOfWork());
            }
            if (hasSectionCoreContent()) {
                codedOutputStreamMicro.writeMessage(6, getSectionCoreContent());
            }
            if (hasTemplate()) {
                codedOutputStreamMicro.writeMessage(7, getTemplate());
            }
            Iterator<Badge> it2 = getBadgeForCreatorList().iterator();
            while (it2.hasNext()) {
                codedOutputStreamMicro.writeMessage(8, it2.next());
            }
            Iterator<Badge> it3 = getBadgeForDocList().iterator();
            while (it3.hasNext()) {
                codedOutputStreamMicro.writeMessage(9, it3.next());
            }
            if (hasLink()) {
                codedOutputStreamMicro.writeMessage(10, getLink());
            }
            if (hasSectionCrossSell()) {
                codedOutputStreamMicro.writeMessage(11, getSectionCrossSell());
            }
            if (hasSectionRelatedDocType()) {
                codedOutputStreamMicro.writeMessage(12, getSectionRelatedDocType());
            }
            Iterator<PromotedDoc> it4 = getPromotedDocList().iterator();
            while (it4.hasNext()) {
                codedOutputStreamMicro.writeMessage(13, it4.next());
            }
        }
    }

    public static final class Badge extends MessageMicro {
        private boolean hasBrowseUrl;
        private boolean hasTitle;
        private String title_ = "";
        private List<Doc.Image> image_ = Collections.emptyList();
        private String browseUrl_ = "";
        private int cachedSize = -1;

        public Badge addImage(Doc.Image image) {
            if (image == null) {
                throw new NullPointerException();
            }
            if (this.image_.isEmpty()) {
                this.image_ = new ArrayList();
            }
            this.image_.add(image);
            return this;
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

        public List<Doc.Image> getImageList() {
            return this.image_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasTitle() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getTitle()) : 0;
            Iterator<Doc.Image> it = getImageList().iterator();
            while (it.hasNext()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(2, it.next());
            }
            if (hasBrowseUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(3, getBrowseUrl());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public String getTitle() {
            return this.title_;
        }

        public boolean hasBrowseUrl() {
            return this.hasBrowseUrl;
        }

        public boolean hasTitle() {
            return this.hasTitle;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Badge mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setTitle(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        Doc.Image image = new Doc.Image();
                        codedInputStreamMicro.readMessage(image);
                        addImage(image);
                        break;
                    case 26:
                        setBrowseUrl(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public Badge setBrowseUrl(String str) {
            this.hasBrowseUrl = true;
            this.browseUrl_ = str;
            return this;
        }

        public Badge setTitle(String str) {
            this.hasTitle = true;
            this.title_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasTitle()) {
                codedOutputStreamMicro.writeString(1, getTitle());
            }
            Iterator<Doc.Image> it = getImageList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(2, it.next());
            }
            if (hasBrowseUrl()) {
                codedOutputStreamMicro.writeString(3, getBrowseUrl());
            }
        }
    }

    public static final class ContainerWithBanner extends MessageMicro {
        private boolean hasColorThemeArgb;
        private String colorThemeArgb_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getColorThemeArgb() {
            return this.colorThemeArgb_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasColorThemeArgb() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getColorThemeArgb()) : 0;
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasColorThemeArgb() {
            return this.hasColorThemeArgb;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public ContainerWithBanner mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setColorThemeArgb(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public ContainerWithBanner setColorThemeArgb(String str) {
            this.hasColorThemeArgb = true;
            this.colorThemeArgb_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasColorThemeArgb()) {
                codedOutputStreamMicro.writeString(1, getColorThemeArgb());
            }
        }
    }

    public static final class DealOfTheDay extends MessageMicro {
        private boolean hasColorThemeArgb;
        private boolean hasFeaturedHeader;
        private String featuredHeader_ = "";
        private String colorThemeArgb_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getColorThemeArgb() {
            return this.colorThemeArgb_;
        }

        public String getFeaturedHeader() {
            return this.featuredHeader_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasFeaturedHeader() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getFeaturedHeader()) : 0;
            if (hasColorThemeArgb()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getColorThemeArgb());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasColorThemeArgb() {
            return this.hasColorThemeArgb;
        }

        public boolean hasFeaturedHeader() {
            return this.hasFeaturedHeader;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public DealOfTheDay mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setFeaturedHeader(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setColorThemeArgb(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public DealOfTheDay setColorThemeArgb(String str) {
            this.hasColorThemeArgb = true;
            this.colorThemeArgb_ = str;
            return this;
        }

        public DealOfTheDay setFeaturedHeader(String str) {
            this.hasFeaturedHeader = true;
            this.featuredHeader_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasFeaturedHeader()) {
                codedOutputStreamMicro.writeString(1, getFeaturedHeader());
            }
            if (hasColorThemeArgb()) {
                codedOutputStreamMicro.writeString(2, getColorThemeArgb());
            }
        }
    }

    public static final class EditorialSeriesContainer extends MessageMicro {
        private boolean hasColorThemeArgb;
        private boolean hasEpisodeSubtitle;
        private boolean hasEpisodeTitle;
        private boolean hasSeriesSubtitle;
        private boolean hasSeriesTitle;
        private String seriesTitle_ = "";
        private String seriesSubtitle_ = "";
        private String episodeTitle_ = "";
        private String episodeSubtitle_ = "";
        private String colorThemeArgb_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getColorThemeArgb() {
            return this.colorThemeArgb_;
        }

        public String getEpisodeSubtitle() {
            return this.episodeSubtitle_;
        }

        public String getEpisodeTitle() {
            return this.episodeTitle_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasSeriesTitle() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getSeriesTitle()) : 0;
            if (hasSeriesSubtitle()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getSeriesSubtitle());
            }
            if (hasEpisodeTitle()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(3, getEpisodeTitle());
            }
            if (hasEpisodeSubtitle()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(4, getEpisodeSubtitle());
            }
            if (hasColorThemeArgb()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(5, getColorThemeArgb());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public String getSeriesSubtitle() {
            return this.seriesSubtitle_;
        }

        public String getSeriesTitle() {
            return this.seriesTitle_;
        }

        public boolean hasColorThemeArgb() {
            return this.hasColorThemeArgb;
        }

        public boolean hasEpisodeSubtitle() {
            return this.hasEpisodeSubtitle;
        }

        public boolean hasEpisodeTitle() {
            return this.hasEpisodeTitle;
        }

        public boolean hasSeriesSubtitle() {
            return this.hasSeriesSubtitle;
        }

        public boolean hasSeriesTitle() {
            return this.hasSeriesTitle;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public EditorialSeriesContainer mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setSeriesTitle(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setSeriesSubtitle(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        setEpisodeTitle(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        setEpisodeSubtitle(codedInputStreamMicro.readString());
                        break;
                    case 42:
                        setColorThemeArgb(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public EditorialSeriesContainer setColorThemeArgb(String str) {
            this.hasColorThemeArgb = true;
            this.colorThemeArgb_ = str;
            return this;
        }

        public EditorialSeriesContainer setEpisodeSubtitle(String str) {
            this.hasEpisodeSubtitle = true;
            this.episodeSubtitle_ = str;
            return this;
        }

        public EditorialSeriesContainer setEpisodeTitle(String str) {
            this.hasEpisodeTitle = true;
            this.episodeTitle_ = str;
            return this;
        }

        public EditorialSeriesContainer setSeriesSubtitle(String str) {
            this.hasSeriesSubtitle = true;
            this.seriesSubtitle_ = str;
            return this;
        }

        public EditorialSeriesContainer setSeriesTitle(String str) {
            this.hasSeriesTitle = true;
            this.seriesTitle_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasSeriesTitle()) {
                codedOutputStreamMicro.writeString(1, getSeriesTitle());
            }
            if (hasSeriesSubtitle()) {
                codedOutputStreamMicro.writeString(2, getSeriesSubtitle());
            }
            if (hasEpisodeTitle()) {
                codedOutputStreamMicro.writeString(3, getEpisodeTitle());
            }
            if (hasEpisodeSubtitle()) {
                codedOutputStreamMicro.writeString(4, getEpisodeSubtitle());
            }
            if (hasColorThemeArgb()) {
                codedOutputStreamMicro.writeString(5, getColorThemeArgb());
            }
        }
    }

    public static final class Link extends MessageMicro {
        private boolean hasUri;
        private String uri_ = "";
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
            int iComputeStringSize = hasUri() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getUri()) : 0;
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public String getUri() {
            return this.uri_;
        }

        public boolean hasUri() {
            return this.hasUri;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Link mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setUri(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public Link setUri(String str) {
            this.hasUri = true;
            this.uri_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasUri()) {
                codedOutputStreamMicro.writeString(1, getUri());
            }
        }
    }

    public static final class PlusOneData extends MessageMicro {
        private boolean hasCirclesTotal;
        private boolean hasSetByUser;
        private boolean hasTotal;
        private boolean setByUser_ = false;
        private long total_ = 0;
        private long circlesTotal_ = 0;
        private List<PlusPerson> circlesPeople_ = Collections.emptyList();
        private int cachedSize = -1;

        public PlusOneData addCirclesPeople(PlusPerson plusPerson) {
            if (plusPerson == null) {
                throw new NullPointerException();
            }
            if (this.circlesPeople_.isEmpty()) {
                this.circlesPeople_ = new ArrayList();
            }
            this.circlesPeople_.add(plusPerson);
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public int getCirclesPeopleCount() {
            return this.circlesPeople_.size();
        }

        public List<PlusPerson> getCirclesPeopleList() {
            return this.circlesPeople_;
        }

        public long getCirclesTotal() {
            return this.circlesTotal_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeBoolSize = hasSetByUser() ? 0 + CodedOutputStreamMicro.computeBoolSize(1, getSetByUser()) : 0;
            if (hasTotal()) {
                iComputeBoolSize += CodedOutputStreamMicro.computeInt64Size(2, getTotal());
            }
            if (hasCirclesTotal()) {
                iComputeBoolSize += CodedOutputStreamMicro.computeInt64Size(3, getCirclesTotal());
            }
            Iterator<PlusPerson> it = getCirclesPeopleList().iterator();
            while (it.hasNext()) {
                iComputeBoolSize += CodedOutputStreamMicro.computeMessageSize(4, it.next());
            }
            this.cachedSize = iComputeBoolSize;
            return iComputeBoolSize;
        }

        public boolean getSetByUser() {
            return this.setByUser_;
        }

        public long getTotal() {
            return this.total_;
        }

        public boolean hasCirclesTotal() {
            return this.hasCirclesTotal;
        }

        public boolean hasSetByUser() {
            return this.hasSetByUser;
        }

        public boolean hasTotal() {
            return this.hasTotal;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public PlusOneData mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setSetByUser(codedInputStreamMicro.readBool());
                        break;
                    case 16:
                        setTotal(codedInputStreamMicro.readInt64());
                        break;
                    case 24:
                        setCirclesTotal(codedInputStreamMicro.readInt64());
                        break;
                    case 34:
                        PlusPerson plusPerson = new PlusPerson();
                        codedInputStreamMicro.readMessage(plusPerson);
                        addCirclesPeople(plusPerson);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public PlusOneData setCirclesTotal(long j) {
            this.hasCirclesTotal = true;
            this.circlesTotal_ = j;
            return this;
        }

        public PlusOneData setSetByUser(boolean z) {
            this.hasSetByUser = true;
            this.setByUser_ = z;
            return this;
        }

        public PlusOneData setTotal(long j) {
            this.hasTotal = true;
            this.total_ = j;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasSetByUser()) {
                codedOutputStreamMicro.writeBool(1, getSetByUser());
            }
            if (hasTotal()) {
                codedOutputStreamMicro.writeInt64(2, getTotal());
            }
            if (hasCirclesTotal()) {
                codedOutputStreamMicro.writeInt64(3, getCirclesTotal());
            }
            Iterator<PlusPerson> it = getCirclesPeopleList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(4, it.next());
            }
        }
    }

    public static final class PlusPerson extends MessageMicro {
        private boolean hasDisplayName;
        private boolean hasProfileImageUrl;
        private String displayName_ = "";
        private String profileImageUrl_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getDisplayName() {
            return this.displayName_;
        }

        public String getProfileImageUrl() {
            return this.profileImageUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasDisplayName() ? 0 + CodedOutputStreamMicro.computeStringSize(2, getDisplayName()) : 0;
            if (hasProfileImageUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(4, getProfileImageUrl());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasDisplayName() {
            return this.hasDisplayName;
        }

        public boolean hasProfileImageUrl() {
            return this.hasProfileImageUrl;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public PlusPerson mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 18:
                        setDisplayName(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        setProfileImageUrl(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public PlusPerson setDisplayName(String str) {
            this.hasDisplayName = true;
            this.displayName_ = str;
            return this;
        }

        public PlusPerson setProfileImageUrl(String str) {
            this.hasProfileImageUrl = true;
            this.profileImageUrl_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasDisplayName()) {
                codedOutputStreamMicro.writeString(2, getDisplayName());
            }
            if (hasProfileImageUrl()) {
                codedOutputStreamMicro.writeString(4, getProfileImageUrl());
            }
        }
    }

    public static final class PromotedDoc extends MessageMicro {
        private boolean hasDescriptionHtml;
        private boolean hasDetailsUrl;
        private boolean hasSubtitle;
        private boolean hasTitle;
        private String title_ = "";
        private String subtitle_ = "";
        private List<Doc.Image> image_ = Collections.emptyList();
        private String descriptionHtml_ = "";
        private String detailsUrl_ = "";
        private int cachedSize = -1;

        public PromotedDoc addImage(Doc.Image image) {
            if (image == null) {
                throw new NullPointerException();
            }
            if (this.image_.isEmpty()) {
                this.image_ = new ArrayList();
            }
            this.image_.add(image);
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getDescriptionHtml() {
            return this.descriptionHtml_;
        }

        public String getDetailsUrl() {
            return this.detailsUrl_;
        }

        public List<Doc.Image> getImageList() {
            return this.image_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasTitle() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getTitle()) : 0;
            if (hasSubtitle()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getSubtitle());
            }
            Iterator<Doc.Image> it = getImageList().iterator();
            while (it.hasNext()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(3, it.next());
            }
            if (hasDescriptionHtml()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(4, getDescriptionHtml());
            }
            if (hasDetailsUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(5, getDetailsUrl());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public String getSubtitle() {
            return this.subtitle_;
        }

        public String getTitle() {
            return this.title_;
        }

        public boolean hasDescriptionHtml() {
            return this.hasDescriptionHtml;
        }

        public boolean hasDetailsUrl() {
            return this.hasDetailsUrl;
        }

        public boolean hasSubtitle() {
            return this.hasSubtitle;
        }

        public boolean hasTitle() {
            return this.hasTitle;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public PromotedDoc mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setTitle(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setSubtitle(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        Doc.Image image = new Doc.Image();
                        codedInputStreamMicro.readMessage(image);
                        addImage(image);
                        break;
                    case 34:
                        setDescriptionHtml(codedInputStreamMicro.readString());
                        break;
                    case 42:
                        setDetailsUrl(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public PromotedDoc setDescriptionHtml(String str) {
            this.hasDescriptionHtml = true;
            this.descriptionHtml_ = str;
            return this;
        }

        public PromotedDoc setDetailsUrl(String str) {
            this.hasDetailsUrl = true;
            this.detailsUrl_ = str;
            return this;
        }

        public PromotedDoc setSubtitle(String str) {
            this.hasSubtitle = true;
            this.subtitle_ = str;
            return this;
        }

        public PromotedDoc setTitle(String str) {
            this.hasTitle = true;
            this.title_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasTitle()) {
                codedOutputStreamMicro.writeString(1, getTitle());
            }
            if (hasSubtitle()) {
                codedOutputStreamMicro.writeString(2, getSubtitle());
            }
            Iterator<Doc.Image> it = getImageList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(3, it.next());
            }
            if (hasDescriptionHtml()) {
                codedOutputStreamMicro.writeString(4, getDescriptionHtml());
            }
            if (hasDetailsUrl()) {
                codedOutputStreamMicro.writeString(5, getDetailsUrl());
            }
        }
    }

    public static final class SectionMetadata extends MessageMicro {
        private boolean hasBrowseUrl;
        private boolean hasDescriptionHtml;
        private boolean hasHeader;
        private boolean hasListUrl;
        private String header_ = "";
        private String descriptionHtml_ = "";
        private String listUrl_ = "";
        private String browseUrl_ = "";
        private int cachedSize = -1;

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

        public String getDescriptionHtml() {
            return this.descriptionHtml_;
        }

        public String getHeader() {
            return this.header_;
        }

        public String getListUrl() {
            return this.listUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasHeader() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getHeader()) : 0;
            if (hasListUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getListUrl());
            }
            if (hasBrowseUrl()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(3, getBrowseUrl());
            }
            if (hasDescriptionHtml()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(4, getDescriptionHtml());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasBrowseUrl() {
            return this.hasBrowseUrl;
        }

        public boolean hasDescriptionHtml() {
            return this.hasDescriptionHtml;
        }

        public boolean hasHeader() {
            return this.hasHeader;
        }

        public boolean hasListUrl() {
            return this.hasListUrl;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public SectionMetadata mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setHeader(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setListUrl(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        setBrowseUrl(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        setDescriptionHtml(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public SectionMetadata setBrowseUrl(String str) {
            this.hasBrowseUrl = true;
            this.browseUrl_ = str;
            return this;
        }

        public SectionMetadata setDescriptionHtml(String str) {
            this.hasDescriptionHtml = true;
            this.descriptionHtml_ = str;
            return this;
        }

        public SectionMetadata setHeader(String str) {
            this.hasHeader = true;
            this.header_ = str;
            return this;
        }

        public SectionMetadata setListUrl(String str) {
            this.hasListUrl = true;
            this.listUrl_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasHeader()) {
                codedOutputStreamMicro.writeString(1, getHeader());
            }
            if (hasListUrl()) {
                codedOutputStreamMicro.writeString(2, getListUrl());
            }
            if (hasBrowseUrl()) {
                codedOutputStreamMicro.writeString(3, getBrowseUrl());
            }
            if (hasDescriptionHtml()) {
                codedOutputStreamMicro.writeString(4, getDescriptionHtml());
            }
        }
    }

    public static final class SeriesAntenna extends MessageMicro {
        private boolean hasColorThemeArgb;
        private boolean hasEpisodeSubtitle;
        private boolean hasEpisodeTitle;
        private boolean hasSectionAlbums;
        private boolean hasSectionTracks;
        private boolean hasSeriesSubtitle;
        private boolean hasSeriesTitle;
        private String seriesTitle_ = "";
        private String seriesSubtitle_ = "";
        private String episodeTitle_ = "";
        private String episodeSubtitle_ = "";
        private String colorThemeArgb_ = "";
        private SectionMetadata sectionTracks_ = null;
        private SectionMetadata sectionAlbums_ = null;
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getColorThemeArgb() {
            return this.colorThemeArgb_;
        }

        public String getEpisodeSubtitle() {
            return this.episodeSubtitle_;
        }

        public String getEpisodeTitle() {
            return this.episodeTitle_;
        }

        public SectionMetadata getSectionAlbums() {
            return this.sectionAlbums_;
        }

        public SectionMetadata getSectionTracks() {
            return this.sectionTracks_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasSeriesTitle() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getSeriesTitle()) : 0;
            if (hasSeriesSubtitle()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getSeriesSubtitle());
            }
            if (hasEpisodeTitle()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(3, getEpisodeTitle());
            }
            if (hasEpisodeSubtitle()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(4, getEpisodeSubtitle());
            }
            if (hasColorThemeArgb()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(5, getColorThemeArgb());
            }
            if (hasSectionTracks()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(6, getSectionTracks());
            }
            if (hasSectionAlbums()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(7, getSectionAlbums());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public String getSeriesSubtitle() {
            return this.seriesSubtitle_;
        }

        public String getSeriesTitle() {
            return this.seriesTitle_;
        }

        public boolean hasColorThemeArgb() {
            return this.hasColorThemeArgb;
        }

        public boolean hasEpisodeSubtitle() {
            return this.hasEpisodeSubtitle;
        }

        public boolean hasEpisodeTitle() {
            return this.hasEpisodeTitle;
        }

        public boolean hasSectionAlbums() {
            return this.hasSectionAlbums;
        }

        public boolean hasSectionTracks() {
            return this.hasSectionTracks;
        }

        public boolean hasSeriesSubtitle() {
            return this.hasSeriesSubtitle;
        }

        public boolean hasSeriesTitle() {
            return this.hasSeriesTitle;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public SeriesAntenna mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setSeriesTitle(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setSeriesSubtitle(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        setEpisodeTitle(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        setEpisodeSubtitle(codedInputStreamMicro.readString());
                        break;
                    case 42:
                        setColorThemeArgb(codedInputStreamMicro.readString());
                        break;
                    case 50:
                        SectionMetadata sectionMetadata = new SectionMetadata();
                        codedInputStreamMicro.readMessage(sectionMetadata);
                        setSectionTracks(sectionMetadata);
                        break;
                    case 58:
                        SectionMetadata sectionMetadata2 = new SectionMetadata();
                        codedInputStreamMicro.readMessage(sectionMetadata2);
                        setSectionAlbums(sectionMetadata2);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public SeriesAntenna setColorThemeArgb(String str) {
            this.hasColorThemeArgb = true;
            this.colorThemeArgb_ = str;
            return this;
        }

        public SeriesAntenna setEpisodeSubtitle(String str) {
            this.hasEpisodeSubtitle = true;
            this.episodeSubtitle_ = str;
            return this;
        }

        public SeriesAntenna setEpisodeTitle(String str) {
            this.hasEpisodeTitle = true;
            this.episodeTitle_ = str;
            return this;
        }

        public SeriesAntenna setSectionAlbums(SectionMetadata sectionMetadata) {
            if (sectionMetadata == null) {
                throw new NullPointerException();
            }
            this.hasSectionAlbums = true;
            this.sectionAlbums_ = sectionMetadata;
            return this;
        }

        public SeriesAntenna setSectionTracks(SectionMetadata sectionMetadata) {
            if (sectionMetadata == null) {
                throw new NullPointerException();
            }
            this.hasSectionTracks = true;
            this.sectionTracks_ = sectionMetadata;
            return this;
        }

        public SeriesAntenna setSeriesSubtitle(String str) {
            this.hasSeriesSubtitle = true;
            this.seriesSubtitle_ = str;
            return this;
        }

        public SeriesAntenna setSeriesTitle(String str) {
            this.hasSeriesTitle = true;
            this.seriesTitle_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasSeriesTitle()) {
                codedOutputStreamMicro.writeString(1, getSeriesTitle());
            }
            if (hasSeriesSubtitle()) {
                codedOutputStreamMicro.writeString(2, getSeriesSubtitle());
            }
            if (hasEpisodeTitle()) {
                codedOutputStreamMicro.writeString(3, getEpisodeTitle());
            }
            if (hasEpisodeSubtitle()) {
                codedOutputStreamMicro.writeString(4, getEpisodeSubtitle());
            }
            if (hasColorThemeArgb()) {
                codedOutputStreamMicro.writeString(5, getColorThemeArgb());
            }
            if (hasSectionTracks()) {
                codedOutputStreamMicro.writeMessage(6, getSectionTracks());
            }
            if (hasSectionAlbums()) {
                codedOutputStreamMicro.writeMessage(7, getSectionAlbums());
            }
        }
    }

    public static final class Template extends MessageMicro {
        private boolean hasContainerWithBanner;
        private boolean hasDealOfTheDay;
        private boolean hasEditorialSeriesContainer;
        private boolean hasSeriesAntenna;
        private boolean hasTileDetailsReflectedGraphic2X2;
        private boolean hasTileFourBlock4X2;
        private boolean hasTileGraphic2X1;
        private boolean hasTileGraphic4X2;
        private boolean hasTileGraphicColoredTitle2X1;
        private boolean hasTileGraphicColoredTitle4X2;
        private boolean hasTileGraphicUpperLeftTitle2X1;
        private SeriesAntenna seriesAntenna_ = null;
        private TileTemplate tileGraphic2X1_ = null;
        private TileTemplate tileGraphic4X2_ = null;
        private TileTemplate tileGraphicColoredTitle2X1_ = null;
        private TileTemplate tileGraphicUpperLeftTitle2X1_ = null;
        private TileTemplate tileDetailsReflectedGraphic2X2_ = null;
        private TileTemplate tileFourBlock4X2_ = null;
        private TileTemplate tileGraphicColoredTitle4X2_ = null;
        private ContainerWithBanner containerWithBanner_ = null;
        private DealOfTheDay dealOfTheDay_ = null;
        private EditorialSeriesContainer editorialSeriesContainer_ = null;
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public ContainerWithBanner getContainerWithBanner() {
            return this.containerWithBanner_;
        }

        public DealOfTheDay getDealOfTheDay() {
            return this.dealOfTheDay_;
        }

        public EditorialSeriesContainer getEditorialSeriesContainer() {
            return this.editorialSeriesContainer_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeMessageSize = hasSeriesAntenna() ? 0 + CodedOutputStreamMicro.computeMessageSize(1, getSeriesAntenna()) : 0;
            if (hasTileGraphic2X1()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(2, getTileGraphic2X1());
            }
            if (hasTileGraphic4X2()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(3, getTileGraphic4X2());
            }
            if (hasTileGraphicColoredTitle2X1()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(4, getTileGraphicColoredTitle2X1());
            }
            if (hasTileGraphicUpperLeftTitle2X1()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(5, getTileGraphicUpperLeftTitle2X1());
            }
            if (hasTileDetailsReflectedGraphic2X2()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(6, getTileDetailsReflectedGraphic2X2());
            }
            if (hasTileFourBlock4X2()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(7, getTileFourBlock4X2());
            }
            if (hasContainerWithBanner()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(8, getContainerWithBanner());
            }
            if (hasDealOfTheDay()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(9, getDealOfTheDay());
            }
            if (hasTileGraphicColoredTitle4X2()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(10, getTileGraphicColoredTitle4X2());
            }
            if (hasEditorialSeriesContainer()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(11, getEditorialSeriesContainer());
            }
            this.cachedSize = iComputeMessageSize;
            return iComputeMessageSize;
        }

        public SeriesAntenna getSeriesAntenna() {
            return this.seriesAntenna_;
        }

        public TileTemplate getTileDetailsReflectedGraphic2X2() {
            return this.tileDetailsReflectedGraphic2X2_;
        }

        public TileTemplate getTileFourBlock4X2() {
            return this.tileFourBlock4X2_;
        }

        public TileTemplate getTileGraphic2X1() {
            return this.tileGraphic2X1_;
        }

        public TileTemplate getTileGraphic4X2() {
            return this.tileGraphic4X2_;
        }

        public TileTemplate getTileGraphicColoredTitle2X1() {
            return this.tileGraphicColoredTitle2X1_;
        }

        public TileTemplate getTileGraphicColoredTitle4X2() {
            return this.tileGraphicColoredTitle4X2_;
        }

        public TileTemplate getTileGraphicUpperLeftTitle2X1() {
            return this.tileGraphicUpperLeftTitle2X1_;
        }

        public boolean hasContainerWithBanner() {
            return this.hasContainerWithBanner;
        }

        public boolean hasDealOfTheDay() {
            return this.hasDealOfTheDay;
        }

        public boolean hasEditorialSeriesContainer() {
            return this.hasEditorialSeriesContainer;
        }

        public boolean hasSeriesAntenna() {
            return this.hasSeriesAntenna;
        }

        public boolean hasTileDetailsReflectedGraphic2X2() {
            return this.hasTileDetailsReflectedGraphic2X2;
        }

        public boolean hasTileFourBlock4X2() {
            return this.hasTileFourBlock4X2;
        }

        public boolean hasTileGraphic2X1() {
            return this.hasTileGraphic2X1;
        }

        public boolean hasTileGraphic4X2() {
            return this.hasTileGraphic4X2;
        }

        public boolean hasTileGraphicColoredTitle2X1() {
            return this.hasTileGraphicColoredTitle2X1;
        }

        public boolean hasTileGraphicColoredTitle4X2() {
            return this.hasTileGraphicColoredTitle4X2;
        }

        public boolean hasTileGraphicUpperLeftTitle2X1() {
            return this.hasTileGraphicUpperLeftTitle2X1;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Template mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        SeriesAntenna seriesAntenna = new SeriesAntenna();
                        codedInputStreamMicro.readMessage(seriesAntenna);
                        setSeriesAntenna(seriesAntenna);
                        break;
                    case 18:
                        TileTemplate tileTemplate = new TileTemplate();
                        codedInputStreamMicro.readMessage(tileTemplate);
                        setTileGraphic2X1(tileTemplate);
                        break;
                    case 26:
                        TileTemplate tileTemplate2 = new TileTemplate();
                        codedInputStreamMicro.readMessage(tileTemplate2);
                        setTileGraphic4X2(tileTemplate2);
                        break;
                    case 34:
                        TileTemplate tileTemplate3 = new TileTemplate();
                        codedInputStreamMicro.readMessage(tileTemplate3);
                        setTileGraphicColoredTitle2X1(tileTemplate3);
                        break;
                    case 42:
                        TileTemplate tileTemplate4 = new TileTemplate();
                        codedInputStreamMicro.readMessage(tileTemplate4);
                        setTileGraphicUpperLeftTitle2X1(tileTemplate4);
                        break;
                    case 50:
                        TileTemplate tileTemplate5 = new TileTemplate();
                        codedInputStreamMicro.readMessage(tileTemplate5);
                        setTileDetailsReflectedGraphic2X2(tileTemplate5);
                        break;
                    case 58:
                        TileTemplate tileTemplate6 = new TileTemplate();
                        codedInputStreamMicro.readMessage(tileTemplate6);
                        setTileFourBlock4X2(tileTemplate6);
                        break;
                    case 66:
                        ContainerWithBanner containerWithBanner = new ContainerWithBanner();
                        codedInputStreamMicro.readMessage(containerWithBanner);
                        setContainerWithBanner(containerWithBanner);
                        break;
                    case 74:
                        DealOfTheDay dealOfTheDay = new DealOfTheDay();
                        codedInputStreamMicro.readMessage(dealOfTheDay);
                        setDealOfTheDay(dealOfTheDay);
                        break;
                    case 82:
                        TileTemplate tileTemplate7 = new TileTemplate();
                        codedInputStreamMicro.readMessage(tileTemplate7);
                        setTileGraphicColoredTitle4X2(tileTemplate7);
                        break;
                    case 90:
                        EditorialSeriesContainer editorialSeriesContainer = new EditorialSeriesContainer();
                        codedInputStreamMicro.readMessage(editorialSeriesContainer);
                        setEditorialSeriesContainer(editorialSeriesContainer);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public Template setContainerWithBanner(ContainerWithBanner containerWithBanner) {
            if (containerWithBanner == null) {
                throw new NullPointerException();
            }
            this.hasContainerWithBanner = true;
            this.containerWithBanner_ = containerWithBanner;
            return this;
        }

        public Template setDealOfTheDay(DealOfTheDay dealOfTheDay) {
            if (dealOfTheDay == null) {
                throw new NullPointerException();
            }
            this.hasDealOfTheDay = true;
            this.dealOfTheDay_ = dealOfTheDay;
            return this;
        }

        public Template setEditorialSeriesContainer(EditorialSeriesContainer editorialSeriesContainer) {
            if (editorialSeriesContainer == null) {
                throw new NullPointerException();
            }
            this.hasEditorialSeriesContainer = true;
            this.editorialSeriesContainer_ = editorialSeriesContainer;
            return this;
        }

        public Template setSeriesAntenna(SeriesAntenna seriesAntenna) {
            if (seriesAntenna == null) {
                throw new NullPointerException();
            }
            this.hasSeriesAntenna = true;
            this.seriesAntenna_ = seriesAntenna;
            return this;
        }

        public Template setTileDetailsReflectedGraphic2X2(TileTemplate tileTemplate) {
            if (tileTemplate == null) {
                throw new NullPointerException();
            }
            this.hasTileDetailsReflectedGraphic2X2 = true;
            this.tileDetailsReflectedGraphic2X2_ = tileTemplate;
            return this;
        }

        public Template setTileFourBlock4X2(TileTemplate tileTemplate) {
            if (tileTemplate == null) {
                throw new NullPointerException();
            }
            this.hasTileFourBlock4X2 = true;
            this.tileFourBlock4X2_ = tileTemplate;
            return this;
        }

        public Template setTileGraphic2X1(TileTemplate tileTemplate) {
            if (tileTemplate == null) {
                throw new NullPointerException();
            }
            this.hasTileGraphic2X1 = true;
            this.tileGraphic2X1_ = tileTemplate;
            return this;
        }

        public Template setTileGraphic4X2(TileTemplate tileTemplate) {
            if (tileTemplate == null) {
                throw new NullPointerException();
            }
            this.hasTileGraphic4X2 = true;
            this.tileGraphic4X2_ = tileTemplate;
            return this;
        }

        public Template setTileGraphicColoredTitle2X1(TileTemplate tileTemplate) {
            if (tileTemplate == null) {
                throw new NullPointerException();
            }
            this.hasTileGraphicColoredTitle2X1 = true;
            this.tileGraphicColoredTitle2X1_ = tileTemplate;
            return this;
        }

        public Template setTileGraphicColoredTitle4X2(TileTemplate tileTemplate) {
            if (tileTemplate == null) {
                throw new NullPointerException();
            }
            this.hasTileGraphicColoredTitle4X2 = true;
            this.tileGraphicColoredTitle4X2_ = tileTemplate;
            return this;
        }

        public Template setTileGraphicUpperLeftTitle2X1(TileTemplate tileTemplate) {
            if (tileTemplate == null) {
                throw new NullPointerException();
            }
            this.hasTileGraphicUpperLeftTitle2X1 = true;
            this.tileGraphicUpperLeftTitle2X1_ = tileTemplate;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasSeriesAntenna()) {
                codedOutputStreamMicro.writeMessage(1, getSeriesAntenna());
            }
            if (hasTileGraphic2X1()) {
                codedOutputStreamMicro.writeMessage(2, getTileGraphic2X1());
            }
            if (hasTileGraphic4X2()) {
                codedOutputStreamMicro.writeMessage(3, getTileGraphic4X2());
            }
            if (hasTileGraphicColoredTitle2X1()) {
                codedOutputStreamMicro.writeMessage(4, getTileGraphicColoredTitle2X1());
            }
            if (hasTileGraphicUpperLeftTitle2X1()) {
                codedOutputStreamMicro.writeMessage(5, getTileGraphicUpperLeftTitle2X1());
            }
            if (hasTileDetailsReflectedGraphic2X2()) {
                codedOutputStreamMicro.writeMessage(6, getTileDetailsReflectedGraphic2X2());
            }
            if (hasTileFourBlock4X2()) {
                codedOutputStreamMicro.writeMessage(7, getTileFourBlock4X2());
            }
            if (hasContainerWithBanner()) {
                codedOutputStreamMicro.writeMessage(8, getContainerWithBanner());
            }
            if (hasDealOfTheDay()) {
                codedOutputStreamMicro.writeMessage(9, getDealOfTheDay());
            }
            if (hasTileGraphicColoredTitle4X2()) {
                codedOutputStreamMicro.writeMessage(10, getTileGraphicColoredTitle4X2());
            }
            if (hasEditorialSeriesContainer()) {
                codedOutputStreamMicro.writeMessage(11, getEditorialSeriesContainer());
            }
        }
    }

    public static final class TileTemplate extends MessageMicro {
        private boolean hasColorTextArgb;
        private boolean hasColorThemeArgb;
        private String colorThemeArgb_ = "";
        private String colorTextArgb_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getColorTextArgb() {
            return this.colorTextArgb_;
        }

        public String getColorThemeArgb() {
            return this.colorThemeArgb_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasColorThemeArgb() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getColorThemeArgb()) : 0;
            if (hasColorTextArgb()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getColorTextArgb());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasColorTextArgb() {
            return this.hasColorTextArgb;
        }

        public boolean hasColorThemeArgb() {
            return this.hasColorThemeArgb;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public TileTemplate mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setColorThemeArgb(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setColorTextArgb(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public TileTemplate setColorTextArgb(String str) {
            this.hasColorTextArgb = true;
            this.colorTextArgb_ = str;
            return this;
        }

        public TileTemplate setColorThemeArgb(String str) {
            this.hasColorThemeArgb = true;
            this.colorThemeArgb_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasColorThemeArgb()) {
                codedOutputStreamMicro.writeString(1, getColorThemeArgb());
            }
            if (hasColorTextArgb()) {
                codedOutputStreamMicro.writeString(2, getColorTextArgb());
            }
        }
    }

    public static final class Warning extends MessageMicro {
        private boolean hasLocalizedMessage;
        private String localizedMessage_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getLocalizedMessage() {
            return this.localizedMessage_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasLocalizedMessage() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getLocalizedMessage()) : 0;
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasLocalizedMessage() {
            return this.hasLocalizedMessage;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Warning mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setLocalizedMessage(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public Warning setLocalizedMessage(String str) {
            this.hasLocalizedMessage = true;
            this.localizedMessage_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasLocalizedMessage()) {
                codedOutputStreamMicro.writeString(1, getLocalizedMessage());
            }
        }
    }

    private DocAnnotations() {
    }
}
