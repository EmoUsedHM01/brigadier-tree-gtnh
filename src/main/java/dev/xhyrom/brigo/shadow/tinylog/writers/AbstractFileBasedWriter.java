package dev.xhyrom.brigo.shadow.tinylog.writers;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import dev.xhyrom.brigo.shadow.tinylog.writers.raw.BufferedWriterDecorator;
import dev.xhyrom.brigo.shadow.tinylog.writers.raw.ByteArrayWriter;
import dev.xhyrom.brigo.shadow.tinylog.writers.raw.CharsetAdjustmentWriterDecorator;
import dev.xhyrom.brigo.shadow.tinylog.writers.raw.LockedRandomAccessFileWriter;
import dev.xhyrom.brigo.shadow.tinylog.writers.raw.RandomAccessFileWriter;
import dev.xhyrom.brigo.shadow.tinylog.writers.raw.SynchronizedWriterDecorator;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileLock;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Map;

public abstract class AbstractFileBasedWriter extends AbstractWriter {
   protected AbstractFileBasedWriter(Map<String, String> properties) {
      super(properties);
   }

   protected String getFileName() {
      String fileName = this.getStringValue("file");
      if (fileName == null) {
         throw new IllegalArgumentException("File name is missing for writer");
      } else {
         return fileName;
      }
   }

   protected Charset getCharset() {
      String charsetName = this.getStringValue("charset");

      try {
         return charsetName == null ? Charset.defaultCharset() : Charset.forName(charsetName);
      } catch (IllegalArgumentException var3) {
         InternalLogger.log(Level.ERROR, "Invalid charset: " + charsetName);
         return Charset.defaultCharset();
      }
   }

   protected static ByteArrayWriter createByteArrayWriter(
      String fileName, boolean append, boolean buffered, boolean threadSafe, boolean shared, Charset charset
   ) throws IOException {
      File file = new File(fileName).getAbsoluteFile();
      file.getParentFile().mkdirs();
      byte[] charsetHeader = getCharsetHeader(charset);
      RandomAccessFile randomAccessFile = new RandomAccessFile(file, "rw");
      ByteArrayWriter writer;
      if (shared) {
         FileLock lock = randomAccessFile.getChannel().lock();

         try {
            prepareLogFile(randomAccessFile, append, charsetHeader);
         } finally {
            lock.release();
         }

         writer = new LockedRandomAccessFileWriter(randomAccessFile);
      } else {
         prepareLogFile(randomAccessFile, append, charsetHeader);
         writer = new RandomAccessFileWriter(randomAccessFile);
      }

      if (buffered) {
         writer = new BufferedWriterDecorator(writer);
      }

      if (threadSafe) {
         writer = new SynchronizedWriterDecorator(writer, randomAccessFile);
      }

      if (charsetHeader.length > 0) {
         writer = new CharsetAdjustmentWriterDecorator(writer, charsetHeader);
      }

      return writer;
   }

   protected static byte[] getCharsetHeader(Charset charset) {
      byte[] singleSpace = " ".getBytes(charset);
      byte[] doubleSpace = "  ".getBytes(charset);
      return Arrays.copyOf(doubleSpace, singleSpace.length * 2 - doubleSpace.length);
   }

   private static void prepareLogFile(RandomAccessFile randomAccessFile, boolean append, byte[] charsetHeader) throws IOException {
      if (append) {
         randomAccessFile.seek(randomAccessFile.length());
      } else {
         randomAccessFile.setLength(0L);
      }

      if (charsetHeader.length > 0 && randomAccessFile.length() == 0L) {
         randomAccessFile.write(charsetHeader, 0, charsetHeader.length);
      }
   }
}
