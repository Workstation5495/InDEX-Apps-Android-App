package com.google.android.finsky.remoting.protos;

import com.google.protobuf.micro.CodedInputStreamMicro;
import com.google.protobuf.micro.CodedOutputStreamMicro;
import com.google.protobuf.micro.MessageMicro;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class Address extends MessageMicro {
    private boolean hasAddressLine1;
    private boolean hasAddressLine2;
    private boolean hasCity;
    private boolean hasDependentLocality;
    private boolean hasIsReduced;
    private boolean hasLanguageCode;
    private boolean hasName;
    private boolean hasPhoneNumber;
    private boolean hasPostalCode;
    private boolean hasPostalCountry;
    private boolean hasSortingCode;
    private boolean hasState;
    private String name_ = "";
    private String addressLine1_ = "";
    private String addressLine2_ = "";
    private String city_ = "";
    private String state_ = "";
    private String postalCode_ = "";
    private String postalCountry_ = "";
    private String dependentLocality_ = "";
    private String sortingCode_ = "";
    private String languageCode_ = "";
    private String phoneNumber_ = "";
    private boolean isReduced_ = false;
    private int cachedSize = -1;

    public String getAddressLine1() {
        return this.addressLine1_;
    }

    public String getAddressLine2() {
        return this.addressLine2_;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public int getCachedSize() {
        if (this.cachedSize < 0) {
            getSerializedSize();
        }
        return this.cachedSize;
    }

    public String getCity() {
        return this.city_;
    }

    public String getDependentLocality() {
        return this.dependentLocality_;
    }

    public boolean getIsReduced() {
        return this.isReduced_;
    }

    public String getLanguageCode() {
        return this.languageCode_;
    }

    public String getName() {
        return this.name_;
    }

    public String getPhoneNumber() {
        return this.phoneNumber_;
    }

    public String getPostalCode() {
        return this.postalCode_;
    }

    public String getPostalCountry() {
        return this.postalCountry_;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public int getSerializedSize() {
        int iComputeStringSize = hasName() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getName()) : 0;
        if (hasAddressLine1()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getAddressLine1());
        }
        if (hasAddressLine2()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(3, getAddressLine2());
        }
        if (hasCity()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(4, getCity());
        }
        if (hasState()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(5, getState());
        }
        if (hasPostalCode()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(6, getPostalCode());
        }
        if (hasPostalCountry()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(7, getPostalCountry());
        }
        if (hasDependentLocality()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(8, getDependentLocality());
        }
        if (hasSortingCode()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(9, getSortingCode());
        }
        if (hasLanguageCode()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(10, getLanguageCode());
        }
        if (hasPhoneNumber()) {
            iComputeStringSize += CodedOutputStreamMicro.computeStringSize(11, getPhoneNumber());
        }
        if (hasIsReduced()) {
            iComputeStringSize += CodedOutputStreamMicro.computeBoolSize(12, getIsReduced());
        }
        this.cachedSize = iComputeStringSize;
        return iComputeStringSize;
    }

    public String getSortingCode() {
        return this.sortingCode_;
    }

    public String getState() {
        return this.state_;
    }

    public boolean hasAddressLine1() {
        return this.hasAddressLine1;
    }

    public boolean hasAddressLine2() {
        return this.hasAddressLine2;
    }

    public boolean hasCity() {
        return this.hasCity;
    }

    public boolean hasDependentLocality() {
        return this.hasDependentLocality;
    }

    public boolean hasIsReduced() {
        return this.hasIsReduced;
    }

    public boolean hasLanguageCode() {
        return this.hasLanguageCode;
    }

    public boolean hasName() {
        return this.hasName;
    }

    public boolean hasPhoneNumber() {
        return this.hasPhoneNumber;
    }

    public boolean hasPostalCode() {
        return this.hasPostalCode;
    }

    public boolean hasPostalCountry() {
        return this.hasPostalCountry;
    }

    public boolean hasSortingCode() {
        return this.hasSortingCode;
    }

    public boolean hasState() {
        return this.hasState;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public Address mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
        while (true) {
            int tag = codedInputStreamMicro.readTag();
            switch (tag) {
                case 0:
                        return this;
                case 10:
                    setName(codedInputStreamMicro.readString());
                    break;
                case 18:
                    setAddressLine1(codedInputStreamMicro.readString());
                    break;
                case 26:
                    setAddressLine2(codedInputStreamMicro.readString());
                    break;
                case 34:
                    setCity(codedInputStreamMicro.readString());
                    break;
                case 42:
                    setState(codedInputStreamMicro.readString());
                    break;
                case 50:
                    setPostalCode(codedInputStreamMicro.readString());
                    break;
                case 58:
                    setPostalCountry(codedInputStreamMicro.readString());
                    break;
                case 66:
                    setDependentLocality(codedInputStreamMicro.readString());
                    break;
                case 74:
                    setSortingCode(codedInputStreamMicro.readString());
                    break;
                case 82:
                    setLanguageCode(codedInputStreamMicro.readString());
                    break;
                case 90:
                    setPhoneNumber(codedInputStreamMicro.readString());
                    break;
                case 96:
                    setIsReduced(codedInputStreamMicro.readBool());
                    break;
                default:
                    if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                    break;
            }
        }
    }

    public Address setAddressLine1(String str) {
        this.hasAddressLine1 = true;
        this.addressLine1_ = str;
        return this;
    }

    public Address setAddressLine2(String str) {
        this.hasAddressLine2 = true;
        this.addressLine2_ = str;
        return this;
    }

    public Address setCity(String str) {
        this.hasCity = true;
        this.city_ = str;
        return this;
    }

    public Address setDependentLocality(String str) {
        this.hasDependentLocality = true;
        this.dependentLocality_ = str;
        return this;
    }

    public Address setIsReduced(boolean z) {
        this.hasIsReduced = true;
        this.isReduced_ = z;
        return this;
    }

    public Address setLanguageCode(String str) {
        this.hasLanguageCode = true;
        this.languageCode_ = str;
        return this;
    }

    public Address setName(String str) {
        this.hasName = true;
        this.name_ = str;
        return this;
    }

    public Address setPhoneNumber(String str) {
        this.hasPhoneNumber = true;
        this.phoneNumber_ = str;
        return this;
    }

    public Address setPostalCode(String str) {
        this.hasPostalCode = true;
        this.postalCode_ = str;
        return this;
    }

    public Address setPostalCountry(String str) {
        this.hasPostalCountry = true;
        this.postalCountry_ = str;
        return this;
    }

    public Address setSortingCode(String str) {
        this.hasSortingCode = true;
        this.sortingCode_ = str;
        return this;
    }

    public Address setState(String str) {
        this.hasState = true;
        this.state_ = str;
        return this;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
        if (hasName()) {
            codedOutputStreamMicro.writeString(1, getName());
        }
        if (hasAddressLine1()) {
            codedOutputStreamMicro.writeString(2, getAddressLine1());
        }
        if (hasAddressLine2()) {
            codedOutputStreamMicro.writeString(3, getAddressLine2());
        }
        if (hasCity()) {
            codedOutputStreamMicro.writeString(4, getCity());
        }
        if (hasState()) {
            codedOutputStreamMicro.writeString(5, getState());
        }
        if (hasPostalCode()) {
            codedOutputStreamMicro.writeString(6, getPostalCode());
        }
        if (hasPostalCountry()) {
            codedOutputStreamMicro.writeString(7, getPostalCountry());
        }
        if (hasDependentLocality()) {
            codedOutputStreamMicro.writeString(8, getDependentLocality());
        }
        if (hasSortingCode()) {
            codedOutputStreamMicro.writeString(9, getSortingCode());
        }
        if (hasLanguageCode()) {
            codedOutputStreamMicro.writeString(10, getLanguageCode());
        }
        if (hasPhoneNumber()) {
            codedOutputStreamMicro.writeString(11, getPhoneNumber());
        }
        if (hasIsReduced()) {
            codedOutputStreamMicro.writeBool(12, getIsReduced());
        }
    }
}
