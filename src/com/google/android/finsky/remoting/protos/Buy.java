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
public final class Buy {

    public static final class BuyResponse extends MessageMicro {
        private boolean hasBaseCheckoutUrl;
        private boolean hasCheckoutInfo;
        private boolean hasCheckoutServiceId;
        private boolean hasCheckoutTokenRequired;
        private boolean hasContinueViaUrl;
        private boolean hasDeprecatedLibraryUpdate;
        private boolean hasIabPermissionError;
        private boolean hasPurchaseCookie;
        private boolean hasPurchaseResponse;
        private boolean hasPurchaseStatusResponse;
        private boolean hasPurchaseStatusUrl;
        private PurchaseNotificationResponse purchaseResponse_ = null;
        private PurchaseStatusResponse purchaseStatusResponse_ = null;
        private CheckoutInfo checkoutInfo_ = null;
        private String continueViaUrl_ = "";
        private boolean checkoutTokenRequired_ = false;
        private String checkoutServiceId_ = "";
        private String baseCheckoutUrl_ = "";
        private String purchaseStatusUrl_ = "";
        private List<DeprecatedTos> deprecatedTos_ = Collections.emptyList();
        private List<String> tosCheckboxHtml_ = Collections.emptyList();
        private int iabPermissionError_ = 0;
        private Library.LibraryUpdate deprecatedLibraryUpdate_ = null;
        private String purchaseCookie_ = "";
        private int cachedSize = -1;

        public static final class CheckoutInfo extends MessageMicro {
            private boolean hasAddInstrumentUrl;
            private boolean hasDeprecatedCheckoutUrl;
            private boolean hasItem;
            private LineItem item_ = null;
            private List<LineItem> subItem_ = Collections.emptyList();
            private List<CheckoutOption> checkoutOption_ = Collections.emptyList();
            private String deprecatedCheckoutUrl_ = "";
            private String addInstrumentUrl_ = "";
            private List<String> footerHtml_ = Collections.emptyList();
            private List<String> footnoteHtml_ = Collections.emptyList();
            private List<Integer> eligibleInstrumentFamily_ = Collections.emptyList();
            private List<CommonDevice.Instrument> eligibleInstrument_ = Collections.emptyList();
            private int cachedSize = -1;

            public static final class CheckoutOption extends MessageMicro {
                private boolean hasCarrierPasswordPrompt;
                private boolean hasEncodedAdjustedCart;
                private boolean hasFormOfPayment;
                private boolean hasInstrument;
                private boolean hasInstrumentFamily;
                private boolean hasInstrumentId;
                private boolean hasPurchaseCookie;
                private boolean hasSelectedInstrument;
                private boolean hasSummary;
                private boolean hasTotal;
                private String formOfPayment_ = "";
                private String instrumentId_ = "";
                private int instrumentFamily_ = 0;
                private List<Integer> instrumentInapplicableReason_ = Collections.emptyList();
                private boolean selectedInstrument_ = false;
                private LineItem summary_ = null;
                private List<LineItem> item_ = Collections.emptyList();
                private List<LineItem> subItem_ = Collections.emptyList();
                private LineItem total_ = null;
                private List<String> footerHtml_ = Collections.emptyList();
                private List<String> footnoteHtml_ = Collections.emptyList();
                private String encodedAdjustedCart_ = "";
                private CommonDevice.Instrument instrument_ = null;
                private CarrierBilling.PasswordPrompt carrierPasswordPrompt_ = null;
                private String purchaseCookie_ = "";
                private int cachedSize = -1;

                public CheckoutOption addFooterHtml(String str) {
                    if (str == null) {
                        throw new NullPointerException();
                    }
                    if (this.footerHtml_.isEmpty()) {
                        this.footerHtml_ = new ArrayList();
                    }
                    this.footerHtml_.add(str);
                    return this;
                }

                public CheckoutOption addFootnoteHtml(String str) {
                    if (str == null) {
                        throw new NullPointerException();
                    }
                    if (this.footnoteHtml_.isEmpty()) {
                        this.footnoteHtml_ = new ArrayList();
                    }
                    this.footnoteHtml_.add(str);
                    return this;
                }

                public CheckoutOption addInstrumentInapplicableReason(int i) {
                    if (this.instrumentInapplicableReason_.isEmpty()) {
                        this.instrumentInapplicableReason_ = new ArrayList();
                    }
                    this.instrumentInapplicableReason_.add(Integer.valueOf(i));
                    return this;
                }

                public CheckoutOption addItem(LineItem lineItem) {
                    if (lineItem == null) {
                        throw new NullPointerException();
                    }
                    if (this.item_.isEmpty()) {
                        this.item_ = new ArrayList();
                    }
                    this.item_.add(lineItem);
                    return this;
                }

                public CheckoutOption addSubItem(LineItem lineItem) {
                    if (lineItem == null) {
                        throw new NullPointerException();
                    }
                    if (this.subItem_.isEmpty()) {
                        this.subItem_ = new ArrayList();
                    }
                    this.subItem_.add(lineItem);
                    return this;
                }

                @Override // com.google.protobuf.micro.MessageMicro
                public int getCachedSize() {
                    if (this.cachedSize < 0) {
                        getSerializedSize();
                    }
                    return this.cachedSize;
                }

                public CarrierBilling.PasswordPrompt getCarrierPasswordPrompt() {
                    return this.carrierPasswordPrompt_;
                }

                public String getEncodedAdjustedCart() {
                    return this.encodedAdjustedCart_;
                }

                public List<String> getFooterHtmlList() {
                    return this.footerHtml_;
                }

                public List<String> getFootnoteHtmlList() {
                    return this.footnoteHtml_;
                }

                public String getFormOfPayment() {
                    return this.formOfPayment_;
                }

                public CommonDevice.Instrument getInstrument() {
                    return this.instrument_;
                }

                public int getInstrumentFamily() {
                    return this.instrumentFamily_;
                }

                public String getInstrumentId() {
                    return this.instrumentId_;
                }

                public List<Integer> getInstrumentInapplicableReasonList() {
                    return this.instrumentInapplicableReason_;
                }

                public List<LineItem> getItemList() {
                    return this.item_;
                }

                public String getPurchaseCookie() {
                    return this.purchaseCookie_;
                }

                public boolean getSelectedInstrument() {
                    return this.selectedInstrument_;
                }

                @Override // com.google.protobuf.micro.MessageMicro
                public int getSerializedSize() {
                    int iComputeStringSize = hasFormOfPayment() ? 0 + CodedOutputStreamMicro.computeStringSize(6, getFormOfPayment()) : 0;
                    if (hasEncodedAdjustedCart()) {
                        iComputeStringSize += CodedOutputStreamMicro.computeStringSize(7, getEncodedAdjustedCart());
                    }
                    if (hasInstrumentId()) {
                        iComputeStringSize += CodedOutputStreamMicro.computeStringSize(15, getInstrumentId());
                    }
                    Iterator<LineItem> it = getItemList().iterator();
                    while (it.hasNext()) {
                        iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(16, it.next());
                    }
                    Iterator<LineItem> it2 = getSubItemList().iterator();
                    while (it2.hasNext()) {
                        iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(17, it2.next());
                    }
                    if (hasTotal()) {
                        iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(18, getTotal());
                    }
                    int iComputeStringSizeNoTag = 0;
                    Iterator<String> it3 = getFooterHtmlList().iterator();
                    while (it3.hasNext()) {
                        iComputeStringSizeNoTag += CodedOutputStreamMicro.computeStringSizeNoTag(it3.next());
                    }
                    int size = iComputeStringSize + iComputeStringSizeNoTag + (getFooterHtmlList().size() * 2);
                    if (hasInstrumentFamily()) {
                        size += CodedOutputStreamMicro.computeInt32Size(29, getInstrumentFamily());
                    }
                    int iComputeInt32SizeNoTag = 0;
                    Iterator<Integer> it4 = getInstrumentInapplicableReasonList().iterator();
                    while (it4.hasNext()) {
                        iComputeInt32SizeNoTag += CodedOutputStreamMicro.computeInt32SizeNoTag(it4.next().intValue());
                    }
                    int size2 = size + iComputeInt32SizeNoTag + (getInstrumentInapplicableReasonList().size() * 2);
                    if (hasSelectedInstrument()) {
                        size2 += CodedOutputStreamMicro.computeBoolSize(32, getSelectedInstrument());
                    }
                    if (hasSummary()) {
                        size2 += CodedOutputStreamMicro.computeMessageSize(33, getSummary());
                    }
                    int iComputeStringSizeNoTag2 = 0;
                    Iterator<String> it5 = getFootnoteHtmlList().iterator();
                    while (it5.hasNext()) {
                        iComputeStringSizeNoTag2 += CodedOutputStreamMicro.computeStringSizeNoTag(it5.next());
                    }
                    int size3 = size2 + iComputeStringSizeNoTag2 + (getFootnoteHtmlList().size() * 2);
                    if (hasCarrierPasswordPrompt()) {
                        size3 += CodedOutputStreamMicro.computeMessageSize(42, getCarrierPasswordPrompt());
                    }
                    if (hasInstrument()) {
                        size3 += CodedOutputStreamMicro.computeMessageSize(43, getInstrument());
                    }
                    if (hasPurchaseCookie()) {
                        size3 += CodedOutputStreamMicro.computeStringSize(45, getPurchaseCookie());
                    }
                    this.cachedSize = size3;
                    return size3;
                }

                public List<LineItem> getSubItemList() {
                    return this.subItem_;
                }

                public LineItem getSummary() {
                    return this.summary_;
                }

                public LineItem getTotal() {
                    return this.total_;
                }

                public boolean hasCarrierPasswordPrompt() {
                    return this.hasCarrierPasswordPrompt;
                }

                public boolean hasEncodedAdjustedCart() {
                    return this.hasEncodedAdjustedCart;
                }

                public boolean hasFormOfPayment() {
                    return this.hasFormOfPayment;
                }

                public boolean hasInstrument() {
                    return this.hasInstrument;
                }

                public boolean hasInstrumentFamily() {
                    return this.hasInstrumentFamily;
                }

                public boolean hasInstrumentId() {
                    return this.hasInstrumentId;
                }

                public boolean hasPurchaseCookie() {
                    return this.hasPurchaseCookie;
                }

                public boolean hasSelectedInstrument() {
                    return this.hasSelectedInstrument;
                }

                public boolean hasSummary() {
                    return this.hasSummary;
                }

                public boolean hasTotal() {
                    return this.hasTotal;
                }

                @Override // com.google.protobuf.micro.MessageMicro
                public CheckoutOption mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
                    while (true) {
                        int tag = codedInputStreamMicro.readTag();
                        switch (tag) {
                            case 0:
                        return this;
                            case 50:
                                setFormOfPayment(codedInputStreamMicro.readString());
                                break;
                            case 58:
                                setEncodedAdjustedCart(codedInputStreamMicro.readString());
                                break;
                            case 122:
                                setInstrumentId(codedInputStreamMicro.readString());
                                break;
                            case 130:
                                LineItem lineItem = new LineItem();
                                codedInputStreamMicro.readMessage(lineItem);
                                addItem(lineItem);
                                break;
                            case 138:
                                LineItem lineItem2 = new LineItem();
                                codedInputStreamMicro.readMessage(lineItem2);
                                addSubItem(lineItem2);
                                break;
                            case 146:
                                LineItem lineItem3 = new LineItem();
                                codedInputStreamMicro.readMessage(lineItem3);
                                setTotal(lineItem3);
                                break;
                            case 154:
                                addFooterHtml(codedInputStreamMicro.readString());
                                break;
                            case 232:
                                setInstrumentFamily(codedInputStreamMicro.readInt32());
                                break;
                            case 240:
                                addInstrumentInapplicableReason(codedInputStreamMicro.readInt32());
                                break;
                            case 256:
                                setSelectedInstrument(codedInputStreamMicro.readBool());
                                break;
                            case 266:
                                LineItem lineItem4 = new LineItem();
                                codedInputStreamMicro.readMessage(lineItem4);
                                setSummary(lineItem4);
                                break;
                            case 282:
                                addFootnoteHtml(codedInputStreamMicro.readString());
                                break;
                            case 338:
                                CarrierBilling.PasswordPrompt passwordPrompt = new CarrierBilling.PasswordPrompt();
                                codedInputStreamMicro.readMessage(passwordPrompt);
                                setCarrierPasswordPrompt(passwordPrompt);
                                break;
                            case 346:
                                CommonDevice.Instrument instrument = new CommonDevice.Instrument();
                                codedInputStreamMicro.readMessage(instrument);
                                setInstrument(instrument);
                                break;
                            case 362:
                                setPurchaseCookie(codedInputStreamMicro.readString());
                                break;
                            default:
                                if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                                break;
                        }
                    }
                }

                public CheckoutOption setCarrierPasswordPrompt(CarrierBilling.PasswordPrompt passwordPrompt) {
                    if (passwordPrompt == null) {
                        throw new NullPointerException();
                    }
                    this.hasCarrierPasswordPrompt = true;
                    this.carrierPasswordPrompt_ = passwordPrompt;
                    return this;
                }

                public CheckoutOption setEncodedAdjustedCart(String str) {
                    this.hasEncodedAdjustedCart = true;
                    this.encodedAdjustedCart_ = str;
                    return this;
                }

                public CheckoutOption setFormOfPayment(String str) {
                    this.hasFormOfPayment = true;
                    this.formOfPayment_ = str;
                    return this;
                }

                public CheckoutOption setInstrument(CommonDevice.Instrument instrument) {
                    if (instrument == null) {
                        throw new NullPointerException();
                    }
                    this.hasInstrument = true;
                    this.instrument_ = instrument;
                    return this;
                }

                public CheckoutOption setInstrumentFamily(int i) {
                    this.hasInstrumentFamily = true;
                    this.instrumentFamily_ = i;
                    return this;
                }

                public CheckoutOption setInstrumentId(String str) {
                    this.hasInstrumentId = true;
                    this.instrumentId_ = str;
                    return this;
                }

                public CheckoutOption setPurchaseCookie(String str) {
                    this.hasPurchaseCookie = true;
                    this.purchaseCookie_ = str;
                    return this;
                }

                public CheckoutOption setSelectedInstrument(boolean z) {
                    this.hasSelectedInstrument = true;
                    this.selectedInstrument_ = z;
                    return this;
                }

                public CheckoutOption setSummary(LineItem lineItem) {
                    if (lineItem == null) {
                        throw new NullPointerException();
                    }
                    this.hasSummary = true;
                    this.summary_ = lineItem;
                    return this;
                }

                public CheckoutOption setTotal(LineItem lineItem) {
                    if (lineItem == null) {
                        throw new NullPointerException();
                    }
                    this.hasTotal = true;
                    this.total_ = lineItem;
                    return this;
                }

                @Override // com.google.protobuf.micro.MessageMicro
                public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
                    if (hasFormOfPayment()) {
                        codedOutputStreamMicro.writeString(6, getFormOfPayment());
                    }
                    if (hasEncodedAdjustedCart()) {
                        codedOutputStreamMicro.writeString(7, getEncodedAdjustedCart());
                    }
                    if (hasInstrumentId()) {
                        codedOutputStreamMicro.writeString(15, getInstrumentId());
                    }
                    Iterator<LineItem> it = getItemList().iterator();
                    while (it.hasNext()) {
                        codedOutputStreamMicro.writeMessage(16, it.next());
                    }
                    Iterator<LineItem> it2 = getSubItemList().iterator();
                    while (it2.hasNext()) {
                        codedOutputStreamMicro.writeMessage(17, it2.next());
                    }
                    if (hasTotal()) {
                        codedOutputStreamMicro.writeMessage(18, getTotal());
                    }
                    Iterator<String> it3 = getFooterHtmlList().iterator();
                    while (it3.hasNext()) {
                        codedOutputStreamMicro.writeString(19, it3.next());
                    }
                    if (hasInstrumentFamily()) {
                        codedOutputStreamMicro.writeInt32(29, getInstrumentFamily());
                    }
                    Iterator<Integer> it4 = getInstrumentInapplicableReasonList().iterator();
                    while (it4.hasNext()) {
                        codedOutputStreamMicro.writeInt32(30, it4.next().intValue());
                    }
                    if (hasSelectedInstrument()) {
                        codedOutputStreamMicro.writeBool(32, getSelectedInstrument());
                    }
                    if (hasSummary()) {
                        codedOutputStreamMicro.writeMessage(33, getSummary());
                    }
                    Iterator<String> it5 = getFootnoteHtmlList().iterator();
                    while (it5.hasNext()) {
                        codedOutputStreamMicro.writeString(35, it5.next());
                    }
                    if (hasCarrierPasswordPrompt()) {
                        codedOutputStreamMicro.writeMessage(42, getCarrierPasswordPrompt());
                    }
                    if (hasInstrument()) {
                        codedOutputStreamMicro.writeMessage(43, getInstrument());
                    }
                    if (hasPurchaseCookie()) {
                        codedOutputStreamMicro.writeString(45, getPurchaseCookie());
                    }
                }
            }

            public CheckoutInfo addCheckoutOption(CheckoutOption checkoutOption) {
                if (checkoutOption == null) {
                    throw new NullPointerException();
                }
                if (this.checkoutOption_.isEmpty()) {
                    this.checkoutOption_ = new ArrayList();
                }
                this.checkoutOption_.add(checkoutOption);
                return this;
            }

            public CheckoutInfo addEligibleInstrument(CommonDevice.Instrument instrument) {
                if (instrument == null) {
                    throw new NullPointerException();
                }
                if (this.eligibleInstrument_.isEmpty()) {
                    this.eligibleInstrument_ = new ArrayList();
                }
                this.eligibleInstrument_.add(instrument);
                return this;
            }

            public CheckoutInfo addEligibleInstrumentFamily(int i) {
                if (this.eligibleInstrumentFamily_.isEmpty()) {
                    this.eligibleInstrumentFamily_ = new ArrayList();
                }
                this.eligibleInstrumentFamily_.add(Integer.valueOf(i));
                return this;
            }

            public CheckoutInfo addFooterHtml(String str) {
                if (str == null) {
                    throw new NullPointerException();
                }
                if (this.footerHtml_.isEmpty()) {
                    this.footerHtml_ = new ArrayList();
                }
                this.footerHtml_.add(str);
                return this;
            }

            public CheckoutInfo addFootnoteHtml(String str) {
                if (str == null) {
                    throw new NullPointerException();
                }
                if (this.footnoteHtml_.isEmpty()) {
                    this.footnoteHtml_ = new ArrayList();
                }
                this.footnoteHtml_.add(str);
                return this;
            }

            public CheckoutInfo addSubItem(LineItem lineItem) {
                if (lineItem == null) {
                    throw new NullPointerException();
                }
                if (this.subItem_.isEmpty()) {
                    this.subItem_ = new ArrayList();
                }
                this.subItem_.add(lineItem);
                return this;
            }

            public String getAddInstrumentUrl() {
                return this.addInstrumentUrl_;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public int getCachedSize() {
                if (this.cachedSize < 0) {
                    getSerializedSize();
                }
                return this.cachedSize;
            }

            public List<CheckoutOption> getCheckoutOptionList() {
                return this.checkoutOption_;
            }

            public String getDeprecatedCheckoutUrl() {
                return this.deprecatedCheckoutUrl_;
            }

            public List<Integer> getEligibleInstrumentFamilyList() {
                return this.eligibleInstrumentFamily_;
            }

            public List<CommonDevice.Instrument> getEligibleInstrumentList() {
                return this.eligibleInstrument_;
            }

            public List<String> getFooterHtmlList() {
                return this.footerHtml_;
            }

            public List<String> getFootnoteHtmlList() {
                return this.footnoteHtml_;
            }

            public LineItem getItem() {
                return this.item_;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public int getSerializedSize() {
                int iComputeMessageSize = hasItem() ? 0 + CodedOutputStreamMicro.computeMessageSize(3, getItem()) : 0;
                Iterator<LineItem> it = getSubItemList().iterator();
                while (it.hasNext()) {
                    iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(4, it.next());
                }
                Iterator<CheckoutOption> it2 = getCheckoutOptionList().iterator();
                while (it2.hasNext()) {
                    iComputeMessageSize += CodedOutputStreamMicro.computeGroupSize(5, it2.next());
                }
                if (hasDeprecatedCheckoutUrl()) {
                    iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(10, getDeprecatedCheckoutUrl());
                }
                if (hasAddInstrumentUrl()) {
                    iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(11, getAddInstrumentUrl());
                }
                int iComputeStringSizeNoTag = 0;
                Iterator<String> it3 = getFooterHtmlList().iterator();
                while (it3.hasNext()) {
                    iComputeStringSizeNoTag += CodedOutputStreamMicro.computeStringSizeNoTag(it3.next());
                }
                int size = iComputeMessageSize + iComputeStringSizeNoTag + (getFooterHtmlList().size() * 2);
                int iComputeInt32SizeNoTag = 0;
                Iterator<Integer> it4 = getEligibleInstrumentFamilyList().iterator();
                while (it4.hasNext()) {
                    iComputeInt32SizeNoTag += CodedOutputStreamMicro.computeInt32SizeNoTag(it4.next().intValue());
                }
                int size2 = size + iComputeInt32SizeNoTag + (getEligibleInstrumentFamilyList().size() * 2);
                int iComputeStringSizeNoTag2 = 0;
                Iterator<String> it5 = getFootnoteHtmlList().iterator();
                while (it5.hasNext()) {
                    iComputeStringSizeNoTag2 += CodedOutputStreamMicro.computeStringSizeNoTag(it5.next());
                }
                int size3 = size2 + iComputeStringSizeNoTag2 + (getFootnoteHtmlList().size() * 2);
                Iterator<CommonDevice.Instrument> it6 = getEligibleInstrumentList().iterator();
                while (it6.hasNext()) {
                    size3 += CodedOutputStreamMicro.computeMessageSize(44, it6.next());
                }
                this.cachedSize = size3;
                return size3;
            }

            public List<LineItem> getSubItemList() {
                return this.subItem_;
            }

            public boolean hasAddInstrumentUrl() {
                return this.hasAddInstrumentUrl;
            }

            public boolean hasDeprecatedCheckoutUrl() {
                return this.hasDeprecatedCheckoutUrl;
            }

            public boolean hasItem() {
                return this.hasItem;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public CheckoutInfo mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
                while (true) {
                    int tag = codedInputStreamMicro.readTag();
                    switch (tag) {
                        case 0:
                        return this;
                        case 26:
                            LineItem lineItem = new LineItem();
                            codedInputStreamMicro.readMessage(lineItem);
                            setItem(lineItem);
                            break;
                        case 34:
                            LineItem lineItem2 = new LineItem();
                            codedInputStreamMicro.readMessage(lineItem2);
                            addSubItem(lineItem2);
                            break;
                        case 43:
                            CheckoutOption checkoutOption = new CheckoutOption();
                            codedInputStreamMicro.readGroup(checkoutOption, 5);
                            addCheckoutOption(checkoutOption);
                            break;
                        case 82:
                            setDeprecatedCheckoutUrl(codedInputStreamMicro.readString());
                            break;
                        case 90:
                            setAddInstrumentUrl(codedInputStreamMicro.readString());
                            break;
                        case 162:
                            addFooterHtml(codedInputStreamMicro.readString());
                            break;
                        case 248:
                            addEligibleInstrumentFamily(codedInputStreamMicro.readInt32());
                            break;
                        case 290:
                            addFootnoteHtml(codedInputStreamMicro.readString());
                            break;
                        case 354:
                            CommonDevice.Instrument instrument = new CommonDevice.Instrument();
                            codedInputStreamMicro.readMessage(instrument);
                            addEligibleInstrument(instrument);
                            break;
                        default:
                            if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                            break;
                    }
                }
            }

            public CheckoutInfo setAddInstrumentUrl(String str) {
                this.hasAddInstrumentUrl = true;
                this.addInstrumentUrl_ = str;
                return this;
            }

            public CheckoutInfo setDeprecatedCheckoutUrl(String str) {
                this.hasDeprecatedCheckoutUrl = true;
                this.deprecatedCheckoutUrl_ = str;
                return this;
            }

            public CheckoutInfo setItem(LineItem lineItem) {
                if (lineItem == null) {
                    throw new NullPointerException();
                }
                this.hasItem = true;
                this.item_ = lineItem;
                return this;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
                if (hasItem()) {
                    codedOutputStreamMicro.writeMessage(3, getItem());
                }
                Iterator<LineItem> it = getSubItemList().iterator();
                while (it.hasNext()) {
                    codedOutputStreamMicro.writeMessage(4, it.next());
                }
                Iterator<CheckoutOption> it2 = getCheckoutOptionList().iterator();
                while (it2.hasNext()) {
                    codedOutputStreamMicro.writeGroup(5, it2.next());
                }
                if (hasDeprecatedCheckoutUrl()) {
                    codedOutputStreamMicro.writeString(10, getDeprecatedCheckoutUrl());
                }
                if (hasAddInstrumentUrl()) {
                    codedOutputStreamMicro.writeString(11, getAddInstrumentUrl());
                }
                Iterator<String> it3 = getFooterHtmlList().iterator();
                while (it3.hasNext()) {
                    codedOutputStreamMicro.writeString(20, it3.next());
                }
                Iterator<Integer> it4 = getEligibleInstrumentFamilyList().iterator();
                while (it4.hasNext()) {
                    codedOutputStreamMicro.writeInt32(31, it4.next().intValue());
                }
                Iterator<String> it5 = getFootnoteHtmlList().iterator();
                while (it5.hasNext()) {
                    codedOutputStreamMicro.writeString(36, it5.next());
                }
                Iterator<CommonDevice.Instrument> it6 = getEligibleInstrumentList().iterator();
                while (it6.hasNext()) {
                    codedOutputStreamMicro.writeMessage(44, it6.next());
                }
            }
        }

        public static final class DeprecatedTos extends MessageMicro {
            private boolean hasTosCheckboxText;
            private boolean hasTosHeaderText;
            private boolean hasTosName;
            private boolean hasTosUrl;
            private String tosName_ = "";
            private String tosHeaderText_ = "";
            private String tosUrl_ = "";
            private String tosCheckboxText_ = "";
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
                int iComputeStringSize = hasTosName() ? 0 + CodedOutputStreamMicro.computeStringSize(25, getTosName()) : 0;
                if (hasTosHeaderText()) {
                    iComputeStringSize += CodedOutputStreamMicro.computeStringSize(26, getTosHeaderText());
                }
                if (hasTosUrl()) {
                    iComputeStringSize += CodedOutputStreamMicro.computeStringSize(27, getTosUrl());
                }
                if (hasTosCheckboxText()) {
                    iComputeStringSize += CodedOutputStreamMicro.computeStringSize(28, getTosCheckboxText());
                }
                this.cachedSize = iComputeStringSize;
                return iComputeStringSize;
            }

            public String getTosCheckboxText() {
                return this.tosCheckboxText_;
            }

            public String getTosHeaderText() {
                return this.tosHeaderText_;
            }

            public String getTosName() {
                return this.tosName_;
            }

            public String getTosUrl() {
                return this.tosUrl_;
            }

            public boolean hasTosCheckboxText() {
                return this.hasTosCheckboxText;
            }

            public boolean hasTosHeaderText() {
                return this.hasTosHeaderText;
            }

            public boolean hasTosName() {
                return this.hasTosName;
            }

            public boolean hasTosUrl() {
                return this.hasTosUrl;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public DeprecatedTos mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
                while (true) {
                    int tag = codedInputStreamMicro.readTag();
                    switch (tag) {
                        case 0:
                        return this;
                        case 202:
                            setTosName(codedInputStreamMicro.readString());
                            break;
                        case 210:
                            setTosHeaderText(codedInputStreamMicro.readString());
                            break;
                        case 218:
                            setTosUrl(codedInputStreamMicro.readString());
                            break;
                        case 226:
                            setTosCheckboxText(codedInputStreamMicro.readString());
                            break;
                        default:
                            if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                            break;
                    }
                }
            }

            public DeprecatedTos setTosCheckboxText(String str) {
                this.hasTosCheckboxText = true;
                this.tosCheckboxText_ = str;
                return this;
            }

            public DeprecatedTos setTosHeaderText(String str) {
                this.hasTosHeaderText = true;
                this.tosHeaderText_ = str;
                return this;
            }

            public DeprecatedTos setTosName(String str) {
                this.hasTosName = true;
                this.tosName_ = str;
                return this;
            }

            public DeprecatedTos setTosUrl(String str) {
                this.hasTosUrl = true;
                this.tosUrl_ = str;
                return this;
            }

            @Override // com.google.protobuf.micro.MessageMicro
            public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
                if (hasTosName()) {
                    codedOutputStreamMicro.writeString(25, getTosName());
                }
                if (hasTosHeaderText()) {
                    codedOutputStreamMicro.writeString(26, getTosHeaderText());
                }
                if (hasTosUrl()) {
                    codedOutputStreamMicro.writeString(27, getTosUrl());
                }
                if (hasTosCheckboxText()) {
                    codedOutputStreamMicro.writeString(28, getTosCheckboxText());
                }
            }
        }

        public BuyResponse addDeprecatedTos(DeprecatedTos deprecatedTos) {
            if (deprecatedTos == null) {
                throw new NullPointerException();
            }
            if (this.deprecatedTos_.isEmpty()) {
                this.deprecatedTos_ = new ArrayList();
            }
            this.deprecatedTos_.add(deprecatedTos);
            return this;
        }

        public BuyResponse addTosCheckboxHtml(String str) {
            if (str == null) {
                throw new NullPointerException();
            }
            if (this.tosCheckboxHtml_.isEmpty()) {
                this.tosCheckboxHtml_ = new ArrayList();
            }
            this.tosCheckboxHtml_.add(str);
            return this;
        }

        public String getBaseCheckoutUrl() {
            return this.baseCheckoutUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public CheckoutInfo getCheckoutInfo() {
            return this.checkoutInfo_;
        }

        public String getCheckoutServiceId() {
            return this.checkoutServiceId_;
        }

        public boolean getCheckoutTokenRequired() {
            return this.checkoutTokenRequired_;
        }

        public String getContinueViaUrl() {
            return this.continueViaUrl_;
        }

        public Library.LibraryUpdate getDeprecatedLibraryUpdate() {
            return this.deprecatedLibraryUpdate_;
        }

        public List<DeprecatedTos> getDeprecatedTosList() {
            return this.deprecatedTos_;
        }

        public int getIabPermissionError() {
            return this.iabPermissionError_;
        }

        public String getPurchaseCookie() {
            return this.purchaseCookie_;
        }

        public PurchaseNotificationResponse getPurchaseResponse() {
            return this.purchaseResponse_;
        }

        public PurchaseStatusResponse getPurchaseStatusResponse() {
            return this.purchaseStatusResponse_;
        }

        public String getPurchaseStatusUrl() {
            return this.purchaseStatusUrl_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeMessageSize = hasPurchaseResponse() ? 0 + CodedOutputStreamMicro.computeMessageSize(1, getPurchaseResponse()) : 0;
            if (hasCheckoutInfo()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeGroupSize(2, getCheckoutInfo());
            }
            if (hasContinueViaUrl()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(8, getContinueViaUrl());
            }
            if (hasPurchaseStatusUrl()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(9, getPurchaseStatusUrl());
            }
            if (hasCheckoutServiceId()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(12, getCheckoutServiceId());
            }
            if (hasCheckoutTokenRequired()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeBoolSize(13, getCheckoutTokenRequired());
            }
            if (hasBaseCheckoutUrl()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeStringSize(14, getBaseCheckoutUrl());
            }
            Iterator<DeprecatedTos> it = getDeprecatedTosList().iterator();
            while (it.hasNext()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeGroupSize(24, it.next());
            }
            int iComputeStringSizeNoTag = 0;
            Iterator<String> it2 = getTosCheckboxHtmlList().iterator();
            while (it2.hasNext()) {
                iComputeStringSizeNoTag += CodedOutputStreamMicro.computeStringSizeNoTag(it2.next());
            }
            int size = iComputeMessageSize + iComputeStringSizeNoTag + (getTosCheckboxHtmlList().size() * 2);
            if (hasIabPermissionError()) {
                size += CodedOutputStreamMicro.computeInt32Size(38, getIabPermissionError());
            }
            if (hasPurchaseStatusResponse()) {
                size += CodedOutputStreamMicro.computeMessageSize(39, getPurchaseStatusResponse());
            }
            if (hasDeprecatedLibraryUpdate()) {
                size += CodedOutputStreamMicro.computeMessageSize(40, getDeprecatedLibraryUpdate());
            }
            if (hasPurchaseCookie()) {
                size += CodedOutputStreamMicro.computeStringSize(46, getPurchaseCookie());
            }
            this.cachedSize = size;
            return size;
        }

        public List<String> getTosCheckboxHtmlList() {
            return this.tosCheckboxHtml_;
        }

        public boolean hasBaseCheckoutUrl() {
            return this.hasBaseCheckoutUrl;
        }

        public boolean hasCheckoutInfo() {
            return this.hasCheckoutInfo;
        }

        public boolean hasCheckoutServiceId() {
            return this.hasCheckoutServiceId;
        }

        public boolean hasCheckoutTokenRequired() {
            return this.hasCheckoutTokenRequired;
        }

        public boolean hasContinueViaUrl() {
            return this.hasContinueViaUrl;
        }

        public boolean hasDeprecatedLibraryUpdate() {
            return this.hasDeprecatedLibraryUpdate;
        }

        public boolean hasIabPermissionError() {
            return this.hasIabPermissionError;
        }

        public boolean hasPurchaseCookie() {
            return this.hasPurchaseCookie;
        }

        public boolean hasPurchaseResponse() {
            return this.hasPurchaseResponse;
        }

        public boolean hasPurchaseStatusResponse() {
            return this.hasPurchaseStatusResponse;
        }

        public boolean hasPurchaseStatusUrl() {
            return this.hasPurchaseStatusUrl;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public BuyResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        PurchaseNotificationResponse purchaseNotificationResponse = new PurchaseNotificationResponse();
                        codedInputStreamMicro.readMessage(purchaseNotificationResponse);
                        setPurchaseResponse(purchaseNotificationResponse);
                        break;
                    case 19:
                        CheckoutInfo checkoutInfo = new CheckoutInfo();
                        codedInputStreamMicro.readGroup(checkoutInfo, 2);
                        setCheckoutInfo(checkoutInfo);
                        break;
                    case 66:
                        setContinueViaUrl(codedInputStreamMicro.readString());
                        break;
                    case 74:
                        setPurchaseStatusUrl(codedInputStreamMicro.readString());
                        break;
                    case 98:
                        setCheckoutServiceId(codedInputStreamMicro.readString());
                        break;
                    case 104:
                        setCheckoutTokenRequired(codedInputStreamMicro.readBool());
                        break;
                    case 114:
                        setBaseCheckoutUrl(codedInputStreamMicro.readString());
                        break;
                    case 195:
                        DeprecatedTos deprecatedTos = new DeprecatedTos();
                        codedInputStreamMicro.readGroup(deprecatedTos, 24);
                        addDeprecatedTos(deprecatedTos);
                        break;
                    case 298:
                        addTosCheckboxHtml(codedInputStreamMicro.readString());
                        break;
                    case 304:
                        setIabPermissionError(codedInputStreamMicro.readInt32());
                        break;
                    case 314:
                        PurchaseStatusResponse purchaseStatusResponse = new PurchaseStatusResponse();
                        codedInputStreamMicro.readMessage(purchaseStatusResponse);
                        setPurchaseStatusResponse(purchaseStatusResponse);
                        break;
                    case 322:
                        Library.LibraryUpdate libraryUpdate = new Library.LibraryUpdate();
                        codedInputStreamMicro.readMessage(libraryUpdate);
                        setDeprecatedLibraryUpdate(libraryUpdate);
                        break;
                    case 370:
                        setPurchaseCookie(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public BuyResponse setBaseCheckoutUrl(String str) {
            this.hasBaseCheckoutUrl = true;
            this.baseCheckoutUrl_ = str;
            return this;
        }

        public BuyResponse setCheckoutInfo(CheckoutInfo checkoutInfo) {
            if (checkoutInfo == null) {
                throw new NullPointerException();
            }
            this.hasCheckoutInfo = true;
            this.checkoutInfo_ = checkoutInfo;
            return this;
        }

        public BuyResponse setCheckoutServiceId(String str) {
            this.hasCheckoutServiceId = true;
            this.checkoutServiceId_ = str;
            return this;
        }

        public BuyResponse setCheckoutTokenRequired(boolean z) {
            this.hasCheckoutTokenRequired = true;
            this.checkoutTokenRequired_ = z;
            return this;
        }

        public BuyResponse setContinueViaUrl(String str) {
            this.hasContinueViaUrl = true;
            this.continueViaUrl_ = str;
            return this;
        }

        public BuyResponse setDeprecatedLibraryUpdate(Library.LibraryUpdate libraryUpdate) {
            if (libraryUpdate == null) {
                throw new NullPointerException();
            }
            this.hasDeprecatedLibraryUpdate = true;
            this.deprecatedLibraryUpdate_ = libraryUpdate;
            return this;
        }

        public BuyResponse setIabPermissionError(int i) {
            this.hasIabPermissionError = true;
            this.iabPermissionError_ = i;
            return this;
        }

        public BuyResponse setPurchaseCookie(String str) {
            this.hasPurchaseCookie = true;
            this.purchaseCookie_ = str;
            return this;
        }

        public BuyResponse setPurchaseResponse(PurchaseNotificationResponse purchaseNotificationResponse) {
            if (purchaseNotificationResponse == null) {
                throw new NullPointerException();
            }
            this.hasPurchaseResponse = true;
            this.purchaseResponse_ = purchaseNotificationResponse;
            return this;
        }

        public BuyResponse setPurchaseStatusResponse(PurchaseStatusResponse purchaseStatusResponse) {
            if (purchaseStatusResponse == null) {
                throw new NullPointerException();
            }
            this.hasPurchaseStatusResponse = true;
            this.purchaseStatusResponse_ = purchaseStatusResponse;
            return this;
        }

        public BuyResponse setPurchaseStatusUrl(String str) {
            this.hasPurchaseStatusUrl = true;
            this.purchaseStatusUrl_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasPurchaseResponse()) {
                codedOutputStreamMicro.writeMessage(1, getPurchaseResponse());
            }
            if (hasCheckoutInfo()) {
                codedOutputStreamMicro.writeGroup(2, getCheckoutInfo());
            }
            if (hasContinueViaUrl()) {
                codedOutputStreamMicro.writeString(8, getContinueViaUrl());
            }
            if (hasPurchaseStatusUrl()) {
                codedOutputStreamMicro.writeString(9, getPurchaseStatusUrl());
            }
            if (hasCheckoutServiceId()) {
                codedOutputStreamMicro.writeString(12, getCheckoutServiceId());
            }
            if (hasCheckoutTokenRequired()) {
                codedOutputStreamMicro.writeBool(13, getCheckoutTokenRequired());
            }
            if (hasBaseCheckoutUrl()) {
                codedOutputStreamMicro.writeString(14, getBaseCheckoutUrl());
            }
            Iterator<DeprecatedTos> it = getDeprecatedTosList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeGroup(24, it.next());
            }
            Iterator<String> it2 = getTosCheckboxHtmlList().iterator();
            while (it2.hasNext()) {
                codedOutputStreamMicro.writeString(37, it2.next());
            }
            if (hasIabPermissionError()) {
                codedOutputStreamMicro.writeInt32(38, getIabPermissionError());
            }
            if (hasPurchaseStatusResponse()) {
                codedOutputStreamMicro.writeMessage(39, getPurchaseStatusResponse());
            }
            if (hasDeprecatedLibraryUpdate()) {
                codedOutputStreamMicro.writeMessage(40, getDeprecatedLibraryUpdate());
            }
            if (hasPurchaseCookie()) {
                codedOutputStreamMicro.writeString(46, getPurchaseCookie());
            }
        }
    }

    public static final class LineItem extends MessageMicro {
        private boolean hasAmount;
        private boolean hasDescription;
        private boolean hasName;
        private boolean hasOffer;
        private String name_ = "";
        private String description_ = "";
        private Common.Offer offer_ = null;
        private Money amount_ = null;
        private int cachedSize = -1;

        public Money getAmount() {
            return this.amount_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getDescription() {
            return this.description_;
        }

        public String getName() {
            return this.name_;
        }

        public Common.Offer getOffer() {
            return this.offer_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeStringSize = hasName() ? 0 + CodedOutputStreamMicro.computeStringSize(1, getName()) : 0;
            if (hasDescription()) {
                iComputeStringSize += CodedOutputStreamMicro.computeStringSize(2, getDescription());
            }
            if (hasOffer()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(3, getOffer());
            }
            if (hasAmount()) {
                iComputeStringSize += CodedOutputStreamMicro.computeMessageSize(4, getAmount());
            }
            this.cachedSize = iComputeStringSize;
            return iComputeStringSize;
        }

        public boolean hasAmount() {
            return this.hasAmount;
        }

        public boolean hasDescription() {
            return this.hasDescription;
        }

        public boolean hasName() {
            return this.hasName;
        }

        public boolean hasOffer() {
            return this.hasOffer;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public LineItem mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        setName(codedInputStreamMicro.readString());
                        break;
                    case 18:
                        setDescription(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        Common.Offer offer = new Common.Offer();
                        codedInputStreamMicro.readMessage(offer);
                        setOffer(offer);
                        break;
                    case 34:
                        Money money = new Money();
                        codedInputStreamMicro.readMessage(money);
                        setAmount(money);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public LineItem setAmount(Money money) {
            if (money == null) {
                throw new NullPointerException();
            }
            this.hasAmount = true;
            this.amount_ = money;
            return this;
        }

        public LineItem setDescription(String str) {
            this.hasDescription = true;
            this.description_ = str;
            return this;
        }

        public LineItem setName(String str) {
            this.hasName = true;
            this.name_ = str;
            return this;
        }

        public LineItem setOffer(Common.Offer offer) {
            if (offer == null) {
                throw new NullPointerException();
            }
            this.hasOffer = true;
            this.offer_ = offer;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasName()) {
                codedOutputStreamMicro.writeString(1, getName());
            }
            if (hasDescription()) {
                codedOutputStreamMicro.writeString(2, getDescription());
            }
            if (hasOffer()) {
                codedOutputStreamMicro.writeMessage(3, getOffer());
            }
            if (hasAmount()) {
                codedOutputStreamMicro.writeMessage(4, getAmount());
            }
        }
    }

    public static final class Money extends MessageMicro {
        private boolean hasCurrencyCode;
        private boolean hasFormattedAmount;
        private boolean hasMicros;
        private long micros_ = 0;
        private String currencyCode_ = "";
        private String formattedAmount_ = "";
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getCurrencyCode() {
            return this.currencyCode_;
        }

        public String getFormattedAmount() {
            return this.formattedAmount_;
        }

        public long getMicros() {
            return this.micros_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt64Size = hasMicros() ? 0 + CodedOutputStreamMicro.computeInt64Size(1, getMicros()) : 0;
            if (hasCurrencyCode()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeStringSize(2, getCurrencyCode());
            }
            if (hasFormattedAmount()) {
                iComputeInt64Size += CodedOutputStreamMicro.computeStringSize(3, getFormattedAmount());
            }
            this.cachedSize = iComputeInt64Size;
            return iComputeInt64Size;
        }

        public boolean hasCurrencyCode() {
            return this.hasCurrencyCode;
        }

        public boolean hasFormattedAmount() {
            return this.hasFormattedAmount;
        }

        public boolean hasMicros() {
            return this.hasMicros;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public Money mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setMicros(codedInputStreamMicro.readInt64());
                        break;
                    case 18:
                        setCurrencyCode(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        setFormattedAmount(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public Money setCurrencyCode(String str) {
            this.hasCurrencyCode = true;
            this.currencyCode_ = str;
            return this;
        }

        public Money setFormattedAmount(String str) {
            this.hasFormattedAmount = true;
            this.formattedAmount_ = str;
            return this;
        }

        public Money setMicros(long j) {
            this.hasMicros = true;
            this.micros_ = j;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasMicros()) {
                codedOutputStreamMicro.writeInt64(1, getMicros());
            }
            if (hasCurrencyCode()) {
                codedOutputStreamMicro.writeString(2, getCurrencyCode());
            }
            if (hasFormattedAmount()) {
                codedOutputStreamMicro.writeString(3, getFormattedAmount());
            }
        }
    }

    public static final class PurchaseNotificationResponse extends MessageMicro {
        private boolean hasDebugInfo;
        private boolean hasLocalizedErrorMessage;
        private boolean hasPurchaseId;
        private boolean hasStatus;
        private int status_ = 0;
        private String purchaseId_ = "";
        private String localizedErrorMessage_ = "";
        private DebugInfo debugInfo_ = null;
        private int cachedSize = -1;

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public DebugInfo getDebugInfo() {
            return this.debugInfo_;
        }

        public String getLocalizedErrorMessage() {
            return this.localizedErrorMessage_;
        }

        public String getPurchaseId() {
            return this.purchaseId_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt32Size = hasStatus() ? 0 + CodedOutputStreamMicro.computeInt32Size(1, getStatus()) : 0;
            if (hasDebugInfo()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeMessageSize(2, getDebugInfo());
            }
            if (hasLocalizedErrorMessage()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(3, getLocalizedErrorMessage());
            }
            if (hasPurchaseId()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(4, getPurchaseId());
            }
            this.cachedSize = iComputeInt32Size;
            return iComputeInt32Size;
        }

        public int getStatus() {
            return this.status_;
        }

        public boolean hasDebugInfo() {
            return this.hasDebugInfo;
        }

        public boolean hasLocalizedErrorMessage() {
            return this.hasLocalizedErrorMessage;
        }

        public boolean hasPurchaseId() {
            return this.hasPurchaseId;
        }

        public boolean hasStatus() {
            return this.hasStatus;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public PurchaseNotificationResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setStatus(codedInputStreamMicro.readInt32());
                        break;
                    case 18:
                        DebugInfo debugInfo = new DebugInfo();
                        codedInputStreamMicro.readMessage(debugInfo);
                        setDebugInfo(debugInfo);
                        break;
                    case 26:
                        setLocalizedErrorMessage(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        setPurchaseId(codedInputStreamMicro.readString());
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public PurchaseNotificationResponse setDebugInfo(DebugInfo debugInfo) {
            if (debugInfo == null) {
                throw new NullPointerException();
            }
            this.hasDebugInfo = true;
            this.debugInfo_ = debugInfo;
            return this;
        }

        public PurchaseNotificationResponse setLocalizedErrorMessage(String str) {
            this.hasLocalizedErrorMessage = true;
            this.localizedErrorMessage_ = str;
            return this;
        }

        public PurchaseNotificationResponse setPurchaseId(String str) {
            this.hasPurchaseId = true;
            this.purchaseId_ = str;
            return this;
        }

        public PurchaseNotificationResponse setStatus(int i) {
            this.hasStatus = true;
            this.status_ = i;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasStatus()) {
                codedOutputStreamMicro.writeInt32(1, getStatus());
            }
            if (hasDebugInfo()) {
                codedOutputStreamMicro.writeMessage(2, getDebugInfo());
            }
            if (hasLocalizedErrorMessage()) {
                codedOutputStreamMicro.writeString(3, getLocalizedErrorMessage());
            }
            if (hasPurchaseId()) {
                codedOutputStreamMicro.writeString(4, getPurchaseId());
            }
        }
    }

    public static final class PurchaseStatusResponse extends MessageMicro {
        private boolean hasAppDeliveryData;
        private boolean hasBriefMessage;
        private boolean hasInfoUrl;
        private boolean hasLibraryUpdate;
        private boolean hasRejectedInstrument;
        private boolean hasStatus;
        private boolean hasStatusMsg;
        private boolean hasStatusTitle;
        private int status_ = 1;
        private String statusMsg_ = "";
        private String statusTitle_ = "";
        private String briefMessage_ = "";
        private String infoUrl_ = "";
        private Library.LibraryUpdate libraryUpdate_ = null;
        private CommonDevice.Instrument rejectedInstrument_ = null;
        private AndroidAppDelivery.AndroidAppDeliveryData appDeliveryData_ = null;
        private int cachedSize = -1;

        public AndroidAppDelivery.AndroidAppDeliveryData getAppDeliveryData() {
            return this.appDeliveryData_;
        }

        public String getBriefMessage() {
            return this.briefMessage_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        public String getInfoUrl() {
            return this.infoUrl_;
        }

        public Library.LibraryUpdate getLibraryUpdate() {
            return this.libraryUpdate_;
        }

        public CommonDevice.Instrument getRejectedInstrument() {
            return this.rejectedInstrument_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeInt32Size = hasStatus() ? 0 + CodedOutputStreamMicro.computeInt32Size(1, getStatus()) : 0;
            if (hasStatusMsg()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(2, getStatusMsg());
            }
            if (hasStatusTitle()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(3, getStatusTitle());
            }
            if (hasBriefMessage()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(4, getBriefMessage());
            }
            if (hasInfoUrl()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeStringSize(5, getInfoUrl());
            }
            if (hasLibraryUpdate()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeMessageSize(6, getLibraryUpdate());
            }
            if (hasRejectedInstrument()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeMessageSize(7, getRejectedInstrument());
            }
            if (hasAppDeliveryData()) {
                iComputeInt32Size += CodedOutputStreamMicro.computeMessageSize(8, getAppDeliveryData());
            }
            this.cachedSize = iComputeInt32Size;
            return iComputeInt32Size;
        }

        public int getStatus() {
            return this.status_;
        }

        public String getStatusMsg() {
            return this.statusMsg_;
        }

        public String getStatusTitle() {
            return this.statusTitle_;
        }

        public boolean hasAppDeliveryData() {
            return this.hasAppDeliveryData;
        }

        public boolean hasBriefMessage() {
            return this.hasBriefMessage;
        }

        public boolean hasInfoUrl() {
            return this.hasInfoUrl;
        }

        public boolean hasLibraryUpdate() {
            return this.hasLibraryUpdate;
        }

        public boolean hasRejectedInstrument() {
            return this.hasRejectedInstrument;
        }

        public boolean hasStatus() {
            return this.hasStatus;
        }

        public boolean hasStatusMsg() {
            return this.hasStatusMsg;
        }

        public boolean hasStatusTitle() {
            return this.hasStatusTitle;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public PurchaseStatusResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 8:
                        setStatus(codedInputStreamMicro.readInt32());
                        break;
                    case 18:
                        setStatusMsg(codedInputStreamMicro.readString());
                        break;
                    case 26:
                        setStatusTitle(codedInputStreamMicro.readString());
                        break;
                    case 34:
                        setBriefMessage(codedInputStreamMicro.readString());
                        break;
                    case 42:
                        setInfoUrl(codedInputStreamMicro.readString());
                        break;
                    case 50:
                        Library.LibraryUpdate libraryUpdate = new Library.LibraryUpdate();
                        codedInputStreamMicro.readMessage(libraryUpdate);
                        setLibraryUpdate(libraryUpdate);
                        break;
                    case 58:
                        CommonDevice.Instrument instrument = new CommonDevice.Instrument();
                        codedInputStreamMicro.readMessage(instrument);
                        setRejectedInstrument(instrument);
                        break;
                    case 66:
                        AndroidAppDelivery.AndroidAppDeliveryData androidAppDeliveryData = new AndroidAppDelivery.AndroidAppDeliveryData();
                        codedInputStreamMicro.readMessage(androidAppDeliveryData);
                        setAppDeliveryData(androidAppDeliveryData);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        public PurchaseStatusResponse setAppDeliveryData(AndroidAppDelivery.AndroidAppDeliveryData androidAppDeliveryData) {
            if (androidAppDeliveryData == null) {
                throw new NullPointerException();
            }
            this.hasAppDeliveryData = true;
            this.appDeliveryData_ = androidAppDeliveryData;
            return this;
        }

        public PurchaseStatusResponse setBriefMessage(String str) {
            this.hasBriefMessage = true;
            this.briefMessage_ = str;
            return this;
        }

        public PurchaseStatusResponse setInfoUrl(String str) {
            this.hasInfoUrl = true;
            this.infoUrl_ = str;
            return this;
        }

        public PurchaseStatusResponse setLibraryUpdate(Library.LibraryUpdate libraryUpdate) {
            if (libraryUpdate == null) {
                throw new NullPointerException();
            }
            this.hasLibraryUpdate = true;
            this.libraryUpdate_ = libraryUpdate;
            return this;
        }

        public PurchaseStatusResponse setRejectedInstrument(CommonDevice.Instrument instrument) {
            if (instrument == null) {
                throw new NullPointerException();
            }
            this.hasRejectedInstrument = true;
            this.rejectedInstrument_ = instrument;
            return this;
        }

        public PurchaseStatusResponse setStatus(int i) {
            this.hasStatus = true;
            this.status_ = i;
            return this;
        }

        public PurchaseStatusResponse setStatusMsg(String str) {
            this.hasStatusMsg = true;
            this.statusMsg_ = str;
            return this;
        }

        public PurchaseStatusResponse setStatusTitle(String str) {
            this.hasStatusTitle = true;
            this.statusTitle_ = str;
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            if (hasStatus()) {
                codedOutputStreamMicro.writeInt32(1, getStatus());
            }
            if (hasStatusMsg()) {
                codedOutputStreamMicro.writeString(2, getStatusMsg());
            }
            if (hasStatusTitle()) {
                codedOutputStreamMicro.writeString(3, getStatusTitle());
            }
            if (hasBriefMessage()) {
                codedOutputStreamMicro.writeString(4, getBriefMessage());
            }
            if (hasInfoUrl()) {
                codedOutputStreamMicro.writeString(5, getInfoUrl());
            }
            if (hasLibraryUpdate()) {
                codedOutputStreamMicro.writeMessage(6, getLibraryUpdate());
            }
            if (hasRejectedInstrument()) {
                codedOutputStreamMicro.writeMessage(7, getRejectedInstrument());
            }
            if (hasAppDeliveryData()) {
                codedOutputStreamMicro.writeMessage(8, getAppDeliveryData());
            }
        }
    }

    private Buy() {
    }
}
