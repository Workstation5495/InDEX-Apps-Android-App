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
public final class FilterRules {

    public static final class Availability extends MessageMicro {
        private boolean hasAvailableIfOwned;
        private boolean hasOfferType;
        private boolean hasRestriction;
        private boolean hasRule;
        private int restriction_ = 1;
        private boolean availableIfOwned_ = false;
        private int offerType_ = 1;
        private Rule rule_ = null;
        private List<PerDeviceAvailabilityRestriction> perDeviceAvailabilityRestriction_ = Collections.emptyList();
        private int cachedSize = -1;

        public static final class PerDeviceAvailabilityRestriction extends MessageMicro {
            private boolean hasAndroidId;
            private boolean hasChannelId;
            private boolean hasDeviceRestriction;
            private long androidId_ = 0;
            private int deviceRestriction_ = 1;
            private long channelId_ = 0;
            private int cachedSize = -1;

            public long getAndroidId() {
                return this.androidId_;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public int getCachedSize() {
                if (this.cachedSize < 0) {
                    getSerializedSize();
                }
                return this.cachedSize;
            }

            public long getChannelId() {
                return this.channelId_;
            }

            public int getDeviceRestriction() {
                return this.deviceRestriction_;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public int getSerializedSize() {
                int iComputeFixed64Size = hasAndroidId() ? 0 + CodedOutputStreamMicro.computeFixed64Size(10, getAndroidId()) : 0;
                if (hasDeviceRestriction()) {
                    iComputeFixed64Size += CodedOutputStreamMicro.computeInt32Size(11, getDeviceRestriction());
                }
                if (hasChannelId()) {
                    iComputeFixed64Size += CodedOutputStreamMicro.computeInt64Size(12, getChannelId());
                }
                this.cachedSize = iComputeFixed64Size;
                return iComputeFixed64Size;
            }

            public boolean hasAndroidId() {
                return this.hasAndroidId;
            }

            public boolean hasChannelId() {
                return this.hasChannelId;
            }

            public boolean hasDeviceRestriction() {
                return this.hasDeviceRestriction;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public PerDeviceAvailabilityRestriction mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
                while (true) {
                    int tag = codedInputStreamMicro.readTag();
                    switch (tag) {
                        case 0:
                        return this;
                        case 81:
                            setAndroidId(codedInputStreamMicro.readFixed64());
                            break;
                        case 88:
                            setDeviceRestriction(codedInputStreamMicro.readInt32());
                            break;
                        case 96:
                            setChannelId(codedInputStreamMicro.readInt64());
                            break;
                        default:
                            if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                            break;
                    }
                }
            }

            public PerDeviceAvailabilityRestriction setAndroidId(long j) {
                this.hasAndroidId = true;
                this.androidId_ = j;
                return this;
            }

            public PerDeviceAvailabilityRestriction setChannelId(long j) {
                this.hasChannelId = true;
                this.channelId_ = j;
                return this;
            }

            public PerDeviceAvailabilityRestriction setDeviceRestriction(int i) {
                this.hasDeviceRestriction = true;
                this.deviceRestriction_ = i;
                return this;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
                if (hasAndroidId()) {
                    codedOutputStreamMicro.writeFixed64(10, getAndroidId());
                }
                if (hasDeviceRestriction()) {
                    codedOutputStreamMicro.writeInt32(11, getDeviceRestriction());
                }
                if (hasChannelId()) {
                    codedOutputStreamMicro.writeInt64(12, getChannelId());
                }
            }
        }

        public Availability addPerDeviceAvailabilityRestriction(PerDeviceAvailabilityRestriction perDeviceAvailabilityRestriction) {
            if (perDeviceAvailabilityRestriction == null) {
                throw new NullPointerException();
            }
            if (this.perDeviceAvailabilityRestriction_.isEmpty()) {
                this.perDeviceAvailabilityRestriction_ = new ArrayList();
            }
            this.perDeviceAvailabilityRestriction_.add(perDeviceAvailabilityRestriction);
            return this;
        }

        public boolean getAvailableIfOwned() {
            return this.availableIfOwned_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public int getOfferType() {
            return this.offerType_;
        }

        public List<PerDeviceAvailabilityRestriction> getPerDeviceAvailabilityRestrictionList() {
            return this.perDeviceAvailabilityRestriction_;
        }

        public int getRestriction() {
            return this.restriction_;
        }

        public Rule getRule() {
            return this.rule_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt32Size = hasRestriction() ? 0 + CodedOutputStreamMicro.computeInt32Size(5, getRestriction()) : 0;
            if (hasOfferType()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeInt32Size(6, getOfferType());
            }
            if (hasRule()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeMessageSize(7, getRule());
            }
            Iterator<PerDeviceAvailabilityRestriction> it = getPerDeviceAvailabilityRestrictionList().iterator();
            while (it.hasNext()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeGroupSize(9, it.next());
            }
            if (hasAvailableIfOwned()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeBoolSize(13, getAvailableIfOwned());
            }
            this.cachedSize = iComputeInt32Size;
            return iComputeInt32Size;
        }

        public boolean hasAvailableIfOwned() {
            return this.hasAvailableIfOwned;
        }

        public boolean hasOfferType() {
            return this.hasOfferType;
        }

        public boolean hasRestriction() {
            return this.hasRestriction;
        }

        public boolean hasRule() {
            return this.hasRule;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Availability mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 40:
                        setRestriction(codedInputStreamMicro.readInt32());
                        break;
                    case 48:
                        setOfferType(codedInputStreamMicro.readInt32());
                        break;
                    case 58:
                        Rule rule = new Rule();
                        codedInputStreamMicro.readMessage(rule);
                        setRule(rule);
                        break;
                    case 75:
                        PerDeviceAvailabilityRestriction perDeviceAvailabilityRestriction = new PerDeviceAvailabilityRestriction();
                        codedInputStreamMicro.readGroup(perDeviceAvailabilityRestriction, 9);
                        addPerDeviceAvailabilityRestriction(perDeviceAvailabilityRestriction);
                        break;
                    case 104:
                        setAvailableIfOwned(codedInputStreamMicro.readBool());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public Availability setAvailableIfOwned(boolean z) {
            this.hasAvailableIfOwned = true;
            this.availableIfOwned_ = z;
            return this;
        }

        public Availability setOfferType(int i) {
            this.hasOfferType = true;
            this.offerType_ = i;
            return this;
        }

        public Availability setRestriction(int i) {
            this.hasRestriction = true;
            this.restriction_ = i;
            return this;
        }

        public Availability setRule(Rule rule) {
            if (rule == null) {
                throw new NullPointerException();
            }
            this.hasRule = true;
            this.rule_ = rule;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasRestriction()) {
                codedOutputStreamMicro.writeInt32(5, getRestriction());
            }
            if (hasOfferType()) {
                codedOutputStreamMicro.writeInt32(6, getOfferType());
            }
            if (hasRule()) {
                codedOutputStreamMicro.writeMessage(7, getRule());
            }
            Iterator<PerDeviceAvailabilityRestriction> it = getPerDeviceAvailabilityRestrictionList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeGroup(9, it.next());
            }
            if (hasAvailableIfOwned()) {
                codedOutputStreamMicro.writeBool(13, getAvailableIfOwned());
            }
        }
    }

    public static final class Rule extends MessageMicro {
        private boolean hasComment;
        private boolean hasKey;
        private boolean hasNegate;
        private boolean hasOperator;
        private boolean hasResponseCode;
        private boolean negate_ = false;
        private int operator_ = 1;
        private int key_ = 1;
        private List<String> stringArg_ = Collections.emptyList();
        private List<Long> stringArgHash_ = Collections.emptyList();
        private List<Long> longArg_ = Collections.emptyList();
        private List<Double> doubleArg_ = Collections.emptyList();
        private List<Integer> constArg_ = Collections.emptyList();
        private List<Rule> subrule_ = Collections.emptyList();
        private int responseCode_ = 1;
        private String comment_ = "";
        private int cachedSize = -1;

        public Rule addConstArg(int i) {
            if (this.constArg_.isEmpty()) {
                this.constArg_ = new ArrayList();
            }
            this.constArg_.add(Integer.valueOf(i));
            return this;
        }

        public Rule addDoubleArg(double d) {
            if (this.doubleArg_.isEmpty()) {
                this.doubleArg_ = new ArrayList();
            }
            this.doubleArg_.add(Double.valueOf(d));
            return this;
        }

        public Rule addLongArg(long j) {
            if (this.longArg_.isEmpty()) {
                this.longArg_ = new ArrayList();
            }
            this.longArg_.add(Long.valueOf(j));
            return this;
        }

        public Rule addStringArg(String str) {
            if (str == null) {
                throw new NullPointerException();
            }
            if (this.stringArg_.isEmpty()) {
                this.stringArg_ = new ArrayList();
            }
            this.stringArg_.add(str);
            return this;
        }

        public Rule addStringArgHash(long j) {
            if (this.stringArgHash_.isEmpty()) {
                this.stringArgHash_ = new ArrayList();
            }
            this.stringArgHash_.add(Long.valueOf(j));
            return this;
        }

        public Rule addSubrule(Rule rule) {
            if (rule == null) {
                throw new NullPointerException();
            }
            if (this.subrule_.isEmpty()) {
                this.subrule_ = new ArrayList();
            }
            this.subrule_.add(rule);
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getComment() {
            return this.comment_;
        }

        public List<Integer> getConstArgList() {
            return this.constArg_;
        }

        public List<Double> getDoubleArgList() {
            return this.doubleArg_;
        }

        public int getKey() {
            return this.key_;
        }

        public List<Long> getLongArgList() {
            return this.longArg_;
        }

        public boolean getNegate() {
            return this.negate_;
        }

        public int getOperator() {
            return this.operator_;
        }

        public int getResponseCode() {
            return this.responseCode_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeBoolSize = hasNegate() ? 0 + CodedOutputStreamMicro.computeBoolSize(1, getNegate()) : 0;
            if (hasOperator()) {
                iComputeBoolSize += CodedOutputStreamMicro.computeInt32Size(2, getOperator());
            }
            if (hasKey()) {
                iComputeBoolSize += CodedOutputStreamMicro.computeInt32Size(3, getKey());
            }
            int iComputeStringSizeNoTag = 0;
            Iterator<String> it = getStringArgList().iterator();
            while (it.hasNext()) {
                iComputeStringSizeNoTag += CodedOutputStreamMicro.computeStringSizeNoTag(it.next());
            }
            int size = iComputeBoolSize + iComputeStringSizeNoTag + (getStringArgList().size() * 1);
            int iComputeInt64SizeNoTag = 0;
            Iterator<Long> it2 = getLongArgList().iterator();
            while (it2.hasNext()) {
                iComputeInt64SizeNoTag += CodedOutputStreamMicro.computeInt64SizeNoTag(it2.next().longValue());
            }
            int size2 = size + iComputeInt64SizeNoTag + (getLongArgList().size() * 1) + (getDoubleArgList().size() * 8) + (getDoubleArgList().size() * 1);
            Iterator<Rule> it3 = getSubruleList().iterator();
            while (it3.hasNext()) {
                size2 += CodedOutputStreamMicro.computeMessageSize(7, it3.next());
            }
            if (hasResponseCode()) {
                size2 += CodedOutputStreamMicro.computeInt32Size(8, getResponseCode());
            }
            if (hasComment()) {
                size2 += CodedOutputStreamMicro.computeStringSize(9, getComment());
            }
            int size3 = size2 + (getStringArgHashList().size() * 8) + (getStringArgHashList().size() * 1);
            int iComputeInt32SizeNoTag = 0;
            Iterator<Integer> it4 = getConstArgList().iterator();
            while (it4.hasNext()) {
                iComputeInt32SizeNoTag += CodedOutputStreamMicro.computeInt32SizeNoTag(it4.next().intValue());
            }
            int size4 = size3 + iComputeInt32SizeNoTag + (getConstArgList().size() * 1);
            this.cachedSize = size4;
            return size4;
        }

        public List<Long> getStringArgHashList() {
            return this.stringArgHash_;
        }

        public List<String> getStringArgList() {
            return this.stringArg_;
        }

        public List<Rule> getSubruleList() {
            return this.subrule_;
        }

        public boolean hasComment() {
            return this.hasComment;
        }

        public boolean hasKey() {
            return this.hasKey;
        }

        public boolean hasNegate() {
            return this.hasNegate;
        }

        public boolean hasOperator() {
            return this.hasOperator;
        }

        public boolean hasResponseCode() {
            return this.hasResponseCode;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Rule mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setNegate(codedInputStreamMicro.readBool());
                        break;
                    case 16:
                        setOperator(codedInputStreamMicro.readInt32());
                        break;
                    case 24:
                        setKey(codedInputStreamMicro.readInt32());
                        break;
                    case 34:
                        addStringArg(codedInputStreamMicro.readString());
                        break;
                    case 40:
                        addLongArg(codedInputStreamMicro.readInt64());
                        break;
                    case 49:
                        addDoubleArg(codedInputStreamMicro.readDouble());
                        break;
                    case 58:
                        Rule rule = new Rule();
                        codedInputStreamMicro.readMessage(rule);
                        addSubrule(rule);
                        break;
                    case 64:
                        setResponseCode(codedInputStreamMicro.readInt32());
                        break;
                    case 74:
                        setComment(codedInputStreamMicro.readString());
                        break;
                    case 81:
                        addStringArgHash(codedInputStreamMicro.readFixed64());
                        break;
                    case 88:
                        addConstArg(codedInputStreamMicro.readInt32());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public Rule setComment(String str) {
            this.hasComment = true;
            this.comment_ = str;
            return this;
        }

        public Rule setKey(int i) {
            this.hasKey = true;
            this.key_ = i;
            return this;
        }

        public Rule setNegate(boolean z) {
            this.hasNegate = true;
            this.negate_ = z;
            return this;
        }

        public Rule setOperator(int i) {
            this.hasOperator = true;
            this.operator_ = i;
            return this;
        }

        public Rule setResponseCode(int i) {
            this.hasResponseCode = true;
            this.responseCode_ = i;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasNegate()) {
                codedOutputStreamMicro.writeBool(1, getNegate());
            }
            if (hasOperator()) {
                codedOutputStreamMicro.writeInt32(2, getOperator());
            }
            if (hasKey()) {
                codedOutputStreamMicro.writeInt32(3, getKey());
            }
            Iterator<String> it = getStringArgList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeString(4, it.next());
            }
            Iterator<Long> it2 = getLongArgList().iterator();
            while (it2.hasNext()) {
                codedOutputStreamMicro.writeInt64(5, it2.next().longValue());
            }
            Iterator<Double> it3 = getDoubleArgList().iterator();
            while (it3.hasNext()) {
                codedOutputStreamMicro.writeDouble(6, it3.next().doubleValue());
            }
            Iterator<Rule> it4 = getSubruleList().iterator();
            while (it4.hasNext()) {
                codedOutputStreamMicro.writeMessage(7, it4.next());
            }
            if (hasResponseCode()) {
                codedOutputStreamMicro.writeInt32(8, getResponseCode());
            }
            if (hasComment()) {
                codedOutputStreamMicro.writeString(9, getComment());
            }
            Iterator<Long> it5 = getStringArgHashList().iterator();
            while (it5.hasNext()) {
                codedOutputStreamMicro.writeFixed64(10, it5.next().longValue());
            }
            Iterator<Integer> it6 = getConstArgList().iterator();
            while (it6.hasNext()) {
                codedOutputStreamMicro.writeInt32(11, it6.next().intValue());
            }
        }
    }

    private FilterRules() {
    }
}
