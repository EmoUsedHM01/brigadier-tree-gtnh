package dev.xhyrom.brigo.shadow.tinylog.writers.raw;

import java.io.IOException;

public final class SynchronizedWriterDecorator implements ByteArrayWriter {
   private final ByteArrayWriter writer;
   private final Object mutex;

   public SynchronizedWriterDecorator(ByteArrayWriter writer, Object mutex) {
      this.writer = writer;
      this.mutex = mutex;
   }

   @Override
   public int readTail(byte[] data, int offset, int length) throws IOException {
      synchronized (this.mutex) {
         return this.writer.readTail(data, offset, length);
      }
   }

   @Override
   public void write(byte[] data, int length) throws IOException {
      this.write(data, 0, length);
   }

   @Override
   public void write(byte[] data, int offset, int length) throws IOException {
      synchronized (this.mutex) {
         this.writer.write(data, offset, length);
      }
   }

   @Override
   public void truncate(int count) throws IOException {
      synchronized (this.mutex) {
         this.writer.truncate(count);
      }
   }

   @Override
   public void flush() throws IOException {
      synchronized (this.mutex) {
         this.writer.flush();
      }
   }

   @Override
   public void close() throws IOException {
      synchronized (this.mutex) {
         this.writer.close();
      }
   }
}
