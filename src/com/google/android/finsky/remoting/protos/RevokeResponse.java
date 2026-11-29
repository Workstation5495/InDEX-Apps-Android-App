package com.google.android.finsky.remoting.protos;

import com.google.protobuf.micro.CodedInputStreamMicro;
import com.google.protobuf.micro.CodedOutputStreamMicro;
import com.google.protobuf.micro.MessageMicro;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class RevokeResponse extends MessageMicro {
    private boolean hasLibraryUpdate;
    private Library.LibraryUpdate libraryUpdate_ = null;
    private int cachedSize = -1;

    @Override // com.google.protobuf.micro.MessageMicro
    public int getCachedSize() {
        if (this.cachedSize < 0) {
            getSerializedSize();
        }
        return this.cachedSize;
    }

    public Library.LibraryUpdate getLibraryUpdate() {
        return this.libraryUpdate_;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public int getSerializedSize() {
        int iComputeMessageSize = hasLibraryUpdate() ? 0 + CodedOutputStreamMicro.computeMessageSize(1, getLibraryUpdate()) : 0;
        this.cachedSize = iComputeMessageSize;
        return iComputeMessageSize;
    }

    public boolean hasLibraryUpdate() {
        return this.hasLibraryUpdate;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public RevokeResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
        while (true) {
            int tag = codedInputStreamMicro.readTag();
            switch (tag) {
                case 0:
                        return this;
                case 10:
                    Library.LibraryUpdate libraryUpdate = new Library.LibraryUpdate();
                    codedInputStreamMicro.readMessage(libraryUpdate);
                    setLibraryUpdate(libraryUpdate);
                    break;
                default:
                    if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                    break;
            }
        }
    }

    public RevokeResponse setLibraryUpdate(Library.LibraryUpdate libraryUpdate) {
        if (libraryUpdate == null) {
            throw new NullPointerException();
        }
        this.hasLibraryUpdate = true;
        this.libraryUpdate_ = libraryUpdate;
        return this;
    }

    @Override // com.google.protobuf.micro.MessageMicro
    public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
        if (hasLibraryUpdate()) {
            codedOutputStreamMicro.writeMessage(1, getLibraryUpdate());
        }
    }
}
