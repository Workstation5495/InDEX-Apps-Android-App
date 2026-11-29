package com.google.android.finsky.remoting.protos;

import com.google.protobuf.micro.CodedInputStreamMicro;
import com.google.protobuf.micro.CodedOutputStreamMicro;
import com.google.protobuf.micro.MessageMicro;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class Rating {

    public static final class AggregateRating extends MessageMicro {
        private boolean hasBayesianMeanRating;
        private boolean hasCommentCount;
        private boolean hasFiveStarRatings;
        private boolean hasFourStarRatings;
        private boolean hasOneStarRatings;
        private boolean hasRatingsCount;
        private boolean hasStarRating;
        private boolean hasThreeStarRatings;
        private boolean hasThumbsDownCount;
        private boolean hasThumbsUpCount;
        private boolean hasTwoStarRatings;
        private boolean hasType;
        private int type_ = 1;
        private float starRating_ = 0.0f;
        private long ratingsCount_ = 0;
        private long commentCount_ = 0;
        private long oneStarRatings_ = 0;
        private long twoStarRatings_ = 0;
        private long threeStarRatings_ = 0;
        private long fourStarRatings_ = 0;
        private long fiveStarRatings_ = 0;
        private double bayesianMeanRating_ = 0.0d;
        private long thumbsUpCount_ = 0;
        private long thumbsDownCount_ = 0;
        private int cachedSize = -1;

        public double getBayesianMeanRating() {
            return this.bayesianMeanRating_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public long getCommentCount() {
            return this.commentCount_;
        }

        public long getFiveStarRatings() {
            return this.fiveStarRatings_;
        }

        public long getFourStarRatings() {
            return this.fourStarRatings_;
        }

        public long getOneStarRatings() {
            return this.oneStarRatings_;
        }

        public long getRatingsCount() {
            return this.ratingsCount_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt32Size = hasType() ? 0 + CodedOutputStreamMicro.computeInt32Size(1, getType()) : 0;
            if (hasStarRating()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeFloatSize(2, getStarRating());
            }
            if (hasRatingsCount()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeUInt64Size(3, getRatingsCount());
            }
            if (hasOneStarRatings()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeUInt64Size(4, getOneStarRatings());
            }
            if (hasTwoStarRatings()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeUInt64Size(5, getTwoStarRatings());
            }
            if (hasThreeStarRatings()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeUInt64Size(6, getThreeStarRatings());
            }
            if (hasFourStarRatings()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeUInt64Size(7, getFourStarRatings());
            }
            if (hasFiveStarRatings()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeUInt64Size(8, getFiveStarRatings());
            }
            if (hasThumbsUpCount()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeUInt64Size(9, getThumbsUpCount());
            }
            if (hasThumbsDownCount()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeUInt64Size(10, getThumbsDownCount());
            }
            if (hasCommentCount()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeUInt64Size(11, getCommentCount());
            }
            if (hasBayesianMeanRating()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeDoubleSize(12, getBayesianMeanRating());
            }
            this.cachedSize = iComputeInt32Size;
            return iComputeInt32Size;
        }

        public float getStarRating() {
            return this.starRating_;
        }

        public long getThreeStarRatings() {
            return this.threeStarRatings_;
        }

        public long getThumbsDownCount() {
            return this.thumbsDownCount_;
        }

        public long getThumbsUpCount() {
            return this.thumbsUpCount_;
        }

        public long getTwoStarRatings() {
            return this.twoStarRatings_;
        }

        public int getType() {
            return this.type_;
        }

        public boolean hasBayesianMeanRating() {
            return this.hasBayesianMeanRating;
        }

        public boolean hasCommentCount() {
            return this.hasCommentCount;
        }

        public boolean hasFiveStarRatings() {
            return this.hasFiveStarRatings;
        }

        public boolean hasFourStarRatings() {
            return this.hasFourStarRatings;
        }

        public boolean hasOneStarRatings() {
            return this.hasOneStarRatings;
        }

        public boolean hasRatingsCount() {
            return this.hasRatingsCount;
        }

        public boolean hasStarRating() {
            return this.hasStarRating;
        }

        public boolean hasThreeStarRatings() {
            return this.hasThreeStarRatings;
        }

        public boolean hasThumbsDownCount() {
            return this.hasThumbsDownCount;
        }

        public boolean hasThumbsUpCount() {
            return this.hasThumbsUpCount;
        }

        public boolean hasTwoStarRatings() {
            return this.hasTwoStarRatings;
        }

        public boolean hasType() {
            return this.hasType;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public AggregateRating mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setType(codedInputStreamMicro.readInt32());
                        break;
                    case 21:
                        setStarRating(codedInputStreamMicro.readFloat());
                        break;
                    case 24:
                        setRatingsCount(codedInputStreamMicro.readUInt64());
                        break;
                    case 32:
                        setOneStarRatings(codedInputStreamMicro.readUInt64());
                        break;
                    case 40:
                        setTwoStarRatings(codedInputStreamMicro.readUInt64());
                        break;
                    case 48:
                        setThreeStarRatings(codedInputStreamMicro.readUInt64());
                        break;
                    case 56:
                        setFourStarRatings(codedInputStreamMicro.readUInt64());
                        break;
                    case 64:
                        setFiveStarRatings(codedInputStreamMicro.readUInt64());
                        break;
                    case 72:
                        setThumbsUpCount(codedInputStreamMicro.readUInt64());
                        break;
                    case 80:
                        setThumbsDownCount(codedInputStreamMicro.readUInt64());
                        break;
                    case 88:
                        setCommentCount(codedInputStreamMicro.readUInt64());
                        break;
                    case 97:
                        setBayesianMeanRating(codedInputStreamMicro.readDouble());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public AggregateRating setBayesianMeanRating(double d) {
            this.hasBayesianMeanRating = true;
            this.bayesianMeanRating_ = d;
            return this;
        }

        public AggregateRating setCommentCount(long j) {
            this.hasCommentCount = true;
            this.commentCount_ = j;
            return this;
        }

        public AggregateRating setFiveStarRatings(long j) {
            this.hasFiveStarRatings = true;
            this.fiveStarRatings_ = j;
            return this;
        }

        public AggregateRating setFourStarRatings(long j) {
            this.hasFourStarRatings = true;
            this.fourStarRatings_ = j;
            return this;
        }

        public AggregateRating setOneStarRatings(long j) {
            this.hasOneStarRatings = true;
            this.oneStarRatings_ = j;
            return this;
        }

        public AggregateRating setRatingsCount(long j) {
            this.hasRatingsCount = true;
            this.ratingsCount_ = j;
            return this;
        }

        public AggregateRating setStarRating(float f) {
            this.hasStarRating = true;
            this.starRating_ = f;
            return this;
        }

        public AggregateRating setThreeStarRatings(long j) {
            this.hasThreeStarRatings = true;
            this.threeStarRatings_ = j;
            return this;
        }

        public AggregateRating setThumbsDownCount(long j) {
            this.hasThumbsDownCount = true;
            this.thumbsDownCount_ = j;
            return this;
        }

        public AggregateRating setThumbsUpCount(long j) {
            this.hasThumbsUpCount = true;
            this.thumbsUpCount_ = j;
            return this;
        }

        public AggregateRating setTwoStarRatings(long j) {
            this.hasTwoStarRatings = true;
            this.twoStarRatings_ = j;
            return this;
        }

        public AggregateRating setType(int i) {
            this.hasType = true;
            this.type_ = i;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasType()) {
                codedOutputStreamMicro.writeInt32(1, getType());
            }
            if (hasStarRating()) {
                codedOutputStreamMicro.writeFloat(2, getStarRating());
            }
            if (hasRatingsCount()) {
                codedOutputStreamMicro.writeUInt64(3, getRatingsCount());
            }
            if (hasOneStarRatings()) {
                codedOutputStreamMicro.writeUInt64(4, getOneStarRatings());
            }
            if (hasTwoStarRatings()) {
                codedOutputStreamMicro.writeUInt64(5, getTwoStarRatings());
            }
            if (hasThreeStarRatings()) {
                codedOutputStreamMicro.writeUInt64(6, getThreeStarRatings());
            }
            if (hasFourStarRatings()) {
                codedOutputStreamMicro.writeUInt64(7, getFourStarRatings());
            }
            if (hasFiveStarRatings()) {
                codedOutputStreamMicro.writeUInt64(8, getFiveStarRatings());
            }
            if (hasThumbsUpCount()) {
                codedOutputStreamMicro.writeUInt64(9, getThumbsUpCount());
            }
            if (hasThumbsDownCount()) {
                codedOutputStreamMicro.writeUInt64(10, getThumbsDownCount());
            }
            if (hasCommentCount()) {
                codedOutputStreamMicro.writeUInt64(11, getCommentCount());
            }
            if (hasBayesianMeanRating()) {
                codedOutputStreamMicro.writeDouble(12, getBayesianMeanRating());
            }
        }
    }

    private Rating() {
    }
}
