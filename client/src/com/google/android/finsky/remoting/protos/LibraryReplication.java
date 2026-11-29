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
public final class LibraryReplication {

    public static final class LibraryReplicationResponse extends MessageMicro {
        private List<Library.LibraryUpdate> update_ = Collections.emptyList();
        private int cachedSize = -1;

        public LibraryReplicationResponse addUpdate(Library.LibraryUpdate libraryUpdate) {
            if (libraryUpdate == null) {
                throw new NullPointerException();
            }
            if (this.update_.isEmpty()) {
                this.update_ = new ArrayList();
            }
            this.update_.add(libraryUpdate);
            return this;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getCachedSize() {
            if (this.cachedSize < 0) {
                getSerializedSize();
            }
            return this.cachedSize;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public int getSerializedSize() {
            int iComputeMessageSize = 0;
            Iterator<Library.LibraryUpdate> it = getUpdateList().iterator();
            while (it.hasNext()) {
                iComputeMessageSize += CodedOutputStreamMicro.computeMessageSize(1, it.next());
            }
            this.cachedSize = iComputeMessageSize;
            return iComputeMessageSize;
        }

        public List<Library.LibraryUpdate> getUpdateList() {
            return this.update_;
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public LibraryReplicationResponse mergeFrom(CodedInputStreamMicro codedInputStreamMicro) throws IOException {
            while (true) {
                int tag = codedInputStreamMicro.readTag();
                switch (tag) {
                    case 0:
                        return this;
                    case 10:
                        Library.LibraryUpdate libraryUpdate = new Library.LibraryUpdate();
                        codedInputStreamMicro.readMessage(libraryUpdate);
                        addUpdate(libraryUpdate);
                        break;
                    default:
                        if (!parseUnknownField(codedInputStreamMicro, tag)) { return this; }
                        break;
                }
            }
        }

        @Override // com.google.protobuf.micro.MessageMicro
        public void writeTo(CodedOutputStreamMicro codedOutputStreamMicro) throws IOException {
            Iterator<Library.LibraryUpdate> it = getUpdateList().iterator();
            while (it.hasNext()) {
                codedOutputStreamMicro.writeMessage(1, it.next());
            }
        }
    }

    private LibraryReplication() {
    }
}
