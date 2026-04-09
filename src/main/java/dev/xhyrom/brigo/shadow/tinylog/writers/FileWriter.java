package dev.xhyrom.brigo.shadow.tinylog.writers;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.writers.raw.ByteArrayWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.Map;

public final class FileWriter extends AbstractFormatPatternWriter {
   private final Charset charset;
   private final ByteArrayWriter writer;

   public FileWriter() throws IOException {
      this(Collections.emptyMap());
   }

   public FileWriter(Map<String, String> properties) throws IOException {
      super(properties);
      String fileName = this.getFileName();
      boolean append = this.getBooleanValue("append");
      boolean buffered = this.getBooleanValue("buffered");
      boolean writingThread = this.getBooleanValue("writingthread");
      this.charset = this.getCharset();
      this.writer = createByteArrayWriter(fileName, append, buffered, !writingThread, false, this.charset);
   }

   @Override
   public void write(LogEntry logEntry) throws IOException {
      byte[] data = this.render(logEntry).getBytes(this.charset);
      this.writer.write(data, 0, data.length);
   }

   @Override
   public void flush() throws IOException {
      this.writer.flush();
   }

   @Override
   public void close() throws IOException {
      this.writer.close();
   }
}
