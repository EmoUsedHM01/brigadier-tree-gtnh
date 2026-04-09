package dev.xhyrom.brigo.shadow.tinylog.writers.raw;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;

public final class LockedRandomAccessFileWriter implements ByteArrayWriter {
   private final RandomAccessFile file;

   public LockedRandomAccessFileWriter(RandomAccessFile file) {
      this.file = file;
   }

   @Override
   public int readTail(byte[] data, int offset, int length) throws IOException {
      FileChannel channel = this.file.getChannel();
      FileLock lock = channel.lock();

      int var9;
      try {
         long fileSize = channel.size();
         int bytesToRead = (int)Math.min(fileSize, (long)length);
         channel.position(fileSize - bytesToRead);
         var9 = this.file.read(data, offset, bytesToRead);
      } finally {
         lock.release();
      }

      return var9;
   }

   @Override
   public void write(byte[] data, int length) throws IOException {
      this.write(data, 0, length);
   }

   @Override
   public void write(byte[] data, int offset, int length) throws IOException {
      FileChannel channel = this.file.getChannel();
      FileLock lock = channel.lock();

      try {
         channel.position(channel.size());
         this.file.write(data, offset, length);
      } finally {
         lock.release();
      }
   }

   @Override
   public void truncate(int count) throws IOException {
      FileChannel channel = this.file.getChannel();
      FileLock lock = channel.lock();

      try {
         this.file.setLength(Math.max(0L, channel.size() - count));
      } finally {
         lock.release();
      }
   }

   @Override
   public void flush() {
   }

   @Override
   public void close() throws IOException {
      this.file.close();
   }
}
