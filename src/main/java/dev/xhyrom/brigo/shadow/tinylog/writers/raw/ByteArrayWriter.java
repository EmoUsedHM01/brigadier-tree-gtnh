package dev.xhyrom.brigo.shadow.tinylog.writers.raw;

import java.io.IOException;

public interface ByteArrayWriter {
   int readTail(byte[] var1, int var2, int var3) throws IOException;

   @Deprecated
   void write(byte[] var1, int var2) throws IOException;

   void write(byte[] var1, int var2, int var3) throws IOException;

   void truncate(int var1) throws IOException;

   void flush() throws IOException;

   void close() throws IOException;
}
