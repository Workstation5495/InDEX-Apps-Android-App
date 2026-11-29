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
public final class Toc {

    public static final class CorpusMetadata extends MessageMicro {
        private boolean hasBackend;
        private boolean hasLandingUrl;
        private boolean hasLibraryName;
        private boolean hasLibraryUrl;
        private boolean hasName;
        private int backend_ = 0;
        private String name_ = "";
        private String landingUrl_ = "";
        private String libraryName_ = "";
        private String libraryUrl_ = "";
        private int cachedSize = -1;

        public int getBackend() {
            return this.backend_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getLandingUrl() {
            return this.landingUrl_;
        }

        public String getLibraryName() {
            return this.libraryName_;
        }

        public String getLibraryUrl() {
            return this.libraryUrl_;
        }

        public String getName() {
            return this.name_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt32Size = hasBackend() ? 0 + CodedOutputStreamMicro.computeInt32Size(1, getBackend()) : 0;
            if (hasName()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(2, getName());
            }
            if (hasLandingUrl()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(3, getLandingUrl());
            }
            if (hasLibraryName()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(4, getLibraryName());
            }
            if (hasLibraryUrl()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(5, getLibraryUrl());
            }
            this.cachedSize = iComputeInt32Size;
            return iComputeInt32Size;
        }

        public boolean hasBackend() {
            return this.hasBackend;
        }

        public boolean hasLandingUrl() {
            return this.hasLandingUrl;
        }

        public boolean hasLibraryName() {
            return this.hasLibraryName;
        }

        public boolean hasLibraryUrl() {
            return this.hasLibraryUrl;
        }

        public boolean hasName() {
            return this.hasName;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public CorpusMetadata mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setBackend(codedInputStreamMicro.readInt32());
                        break;
                    case 18:
                        setName(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        setLandingUrl(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        setLibraryName(codedInputStreamMicro.readString());
                        break;
                    case 42:
                        setLibraryUrl(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public CorpusMetadata setBackend(int i) {
            this.hasBackend = true;
            this.backend_ = i;
            return this;
        }

        public CorpusMetadata setLandingUrl(String str) {
            this.hasLandingUrl = true;
            this.landingUrl_ = str;
            return this;
        }

        public CorpusMetadata setLibraryName(String str) {
            this.hasLibraryName = true;
            this.libraryName_ = str;
            return this;
        }

        public CorpusMetadata setLibraryUrl(String str) {
            this.hasLibraryUrl = true;
            this.libraryUrl_ = str;
            return this;
        }

        public CorpusMetadata setName(String str) {
            this.hasName = true;
            this.name_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasBackend()) {
                codedOutputStreamMicro.writeInt32(1, getBackend());
            }
            if (hasName()) {
                codedOutputStreamMicro.writeString(2, getName());
            }
            if (hasLandingUrl()) {
                codedOutputStreamMicro.writeString(3, getLandingUrl());
            }
            if (hasLibraryName()) {
                codedOutputStreamMicro.writeString(4, getLibraryName());
            }
            if (hasLibraryUrl()) {
                codedOutputStreamMicro.writeString(5, getLibraryUrl());
            }
        }
    }

    public static final class Experiments extends MessageMicro {
        private List<String> experimentId_ = Collections.emptyList();
        private int cachedSize = -1;

        public Experiments addExperimentId(String str) {
            if (str == null) {
                throw new NullPointerException();
            }
            if (this.experimentId_.isEmpty()) {
                this.experimentId_ = new ArrayList();
            }
            this.experimentId_.add(str);
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public List<String> getExperimentIdList() {
            return this.experimentId_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSizeNoTag = 0;
            Iterator<String> it = getExperimentIdList().iterator();
            while (it.hasNext()) {
                iComputeStringSizeNoTag += CodedOutputStreamMicro.computeStringSizeNoTag(it.next());
            }
            int size = 0 + iComputeStringSizeNoTag + (getExperimentIdList().size() * 1);
            this.cachedSize = size;
            return size;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Experiments mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        addExperimentId(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            Iterator<String> it = getExperimentIdList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeString(1, it.next());
            }
        }
    }

    public static final class TocResponse extends MessageMicro {
        private boolean hasExperiments;
        private boolean hasHomeUrl;
        private boolean hasTosCheckboxTextMarketingEmails;
        private boolean hasTosContent;
        private boolean hasTosToken;
        private boolean hasTosVersionDeprecated;
        private boolean hasUserSettings;
        private List<CorpusMetadata> corpus_ = Collections.emptyList();
        private int tosVersionDeprecated_ = 0;
        private String tosContent_ = "";
        private String tosCheckboxTextMarketingEmails_ = "";
        private String tosToken_ = "";
        private String homeUrl_ = "";
        private Experiments experiments_ = null;
        private UserSettings userSettings_ = null;
        private int cachedSize = -1;

        public TocResponse addCorpus(CorpusMetadata corpusMetadata) {
            if (corpusMetadata == null) {
                throw new NullPointerException();
            }
            if (this.corpus_.isEmpty()) {
                this.corpus_ = new ArrayList();
            }
            this.corpus_.add(corpusMetadata);
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public int getCorpusCount() {
            return this.corpus_.size();
        }

        public List<CorpusMetadata> getCorpusList() {
            return this.corpus_;
        }

        public Experiments getExperiments() {
            return this.experiments_;
        }

        public String getHomeUrl() {
            return this.homeUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeMessageSize = 0;
            Iterator<CorpusMetadata> it = getCorpusList().iterator();
            while (it.hasNext()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(1, it.next());
            }
            if (hasTosVersionDeprecated()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeInt32Size(2, getTosVersionDeprecated());
            }
            if (hasTosContent()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(3, getTosContent());
            }
            if (hasHomeUrl()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(4, getHomeUrl());
            }
            if (hasExperiments()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(5, getExperiments());
            }
            if (hasTosCheckboxTextMarketingEmails()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(6, getTosCheckboxTextMarketingEmails());
            }
            if (hasTosToken()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(7, getTosToken());
            }
            if (hasUserSettings()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(8, getUserSettings());
            }
            this.cachedSize = iComputeMessageSize;
            return iComputeMessageSize;
        }

        public String getTosCheckboxTextMarketingEmails() {
            return this.tosCheckboxTextMarketingEmails_;
        }

        public String getTosContent() {
            return this.tosContent_;
        }

        public String getTosToken() {
            return this.tosToken_;
        }

        public int getTosVersionDeprecated() {
            return this.tosVersionDeprecated_;
        }

        public UserSettings getUserSettings() {
            return this.userSettings_;
        }

        public boolean hasExperiments() {
            return this.hasExperiments;
        }

        public boolean hasHomeUrl() {
            return this.hasHomeUrl;
        }

        public boolean hasTosCheckboxTextMarketingEmails() {
            return this.hasTosCheckboxTextMarketingEmails;
        }

        public boolean hasTosContent() {
            return this.hasTosContent;
        }

        public boolean hasTosToken() {
            return this.hasTosToken;
        }

        public boolean hasTosVersionDeprecated() {
            return this.hasTosVersionDeprecated;
        }

        public boolean hasUserSettings() {
            return this.hasUserSettings;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public TocResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        CorpusMetadata corpusMetadata = new CorpusMetadata();
                        codedInputStreamMicro.readMessage(corpusMetadata);
                        addCorpus(corpusMetadata);
                        break;
                    case 16:
                        setTosVersionDeprecated(codedInputStreamMicro.readInt32());
                        break;
                    case 26:
                        setTosContent(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        setHomeUrl(codedInputStreamMicro.readString());
                        break;
                    case 42:
                        Experiments experiments = new Experiments();
                        codedInputStreamMicro.readMessage(experiments);
                        setExperiments(experiments);
                        break;
                    case 50:
                        setTosCheckboxTextMarketingEmails(codedInputStreamMicro.readString());
                        break;
                    case 58:
                        setTosToken(codedInputStreamMicro.readString());
                        break;
                    case 66:
                        UserSettings userSettings = new UserSettings();
                        codedInputStreamMicro.readMessage(userSettings);
                        setUserSettings(userSettings);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public TocResponse setExperiments(Experiments experiments) {
            if (experiments == null) {
                throw new NullPointerException();
            }
            this.hasExperiments = true;
            this.experiments_ = experiments;
            return this;
        }

        public TocResponse setHomeUrl(String str) {
            this.hasHomeUrl = true;
            this.homeUrl_ = str;
            return this;
        }

        public TocResponse setTosCheckboxTextMarketingEmails(String str) {
            this.hasTosCheckboxTextMarketingEmails = true;
            this.tosCheckboxTextMarketingEmails_ = str;
            return this;
        }

        public TocResponse setTosContent(String str) {
            this.hasTosContent = true;
            this.tosContent_ = str;
            return this;
        }

        public TocResponse setTosToken(String str) {
            this.hasTosToken = true;
            this.tosToken_ = str;
            return this;
        }

        public TocResponse setTosVersionDeprecated(int i) {
            this.hasTosVersionDeprecated = true;
            this.tosVersionDeprecated_ = i;
            return this;
        }

        public TocResponse setUserSettings(UserSettings userSettings) {
            if (userSettings == null) {
                throw new NullPointerException();
            }
            this.hasUserSettings = true;
            this.userSettings_ = userSettings;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            Iterator<CorpusMetadata> it = getCorpusList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(1, it.next());
            }
            if (hasTosVersionDeprecated()) {
                codedOutputStreamMicro.writeInt32(2, getTosVersionDeprecated());
            }
            if (hasTosContent()) {
                codedOutputStreamMicro.writeString(3, getTosContent());
            }
            if (hasHomeUrl()) {
                codedOutputStreamMicro.writeString(4, getHomeUrl());
            }
            if (hasExperiments()) {
                codedOutputStreamMicro.writeMessage(5, getExperiments());
            }
            if (hasTosCheckboxTextMarketingEmails()) {
                codedOutputStreamMicro.writeString(6, getTosCheckboxTextMarketingEmails());
            }
            if (hasTosToken()) {
                codedOutputStreamMicro.writeString(7, getTosToken());
            }
            if (hasUserSettings()) {
                codedOutputStreamMicro.writeMessage(8, getUserSettings());
            }
        }
    }

    public static final class UserSettings extends MessageMicro {
        private boolean hasTosCheckboxMarketingEmailsOptedIn;
        private boolean tosCheckboxMarketingEmailsOptedIn_ = false;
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
            int iComputeBoolSize = hasTosCheckboxMarketingEmailsOptedIn() ? 0 + CodedOutputStreamMicro.computeBoolSize(1, getTosCheckboxMarketingEmailsOptedIn()) : 0;
            this.cachedSize = iComputeBoolSize;
            return iComputeBoolSize;
        }

        public boolean getTosCheckboxMarketingEmailsOptedIn() {
            return this.tosCheckboxMarketingEmailsOptedIn_;
        }

        public boolean hasTosCheckboxMarketingEmailsOptedIn() {
            return this.hasTosCheckboxMarketingEmailsOptedIn;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public UserSettings mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setTosCheckboxMarketingEmailsOptedIn(codedInputStreamMicro.readBool());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public UserSettings setTosCheckboxMarketingEmailsOptedIn(boolean z) {
            this.hasTosCheckboxMarketingEmailsOptedIn = true;
            this.tosCheckboxMarketingEmailsOptedIn_ = z;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasTosCheckboxMarketingEmailsOptedIn()) {
                codedOutputStreamMicro.writeBool(1, getTosCheckboxMarketingEmailsOptedIn());
            }
        }
    }

    private Toc() {
    }
}
