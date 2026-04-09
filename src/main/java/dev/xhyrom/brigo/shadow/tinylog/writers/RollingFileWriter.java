package dev.xhyrom.brigo.shadow.tinylog.writers;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.converters.FileConverter;
import dev.xhyrom.brigo.shadow.tinylog.converters.NopFileConverter;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.path.DynamicPath;
import dev.xhyrom.brigo.shadow.tinylog.path.FileTuple;
import dev.xhyrom.brigo.shadow.tinylog.policies.Policy;
import dev.xhyrom.brigo.shadow.tinylog.policies.StartupPolicy;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import dev.xhyrom.brigo.shadow.tinylog.writers.raw.ByteArrayWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement;

public final class RollingFileWriter extends AbstractFormatPatternWriter {
   private final DynamicPath path = new DynamicPath(this.getFileName());
   private final List<Policy> policies = createPolicies(this.getStringValue("policies"));
   private final FileConverter converter = createConverter(this.getStringValue("convert"));
   private final int backups;
   private final boolean buffered;
   private final boolean writingThread;
   private final DynamicPath linkToLatest;
   private final Charset charset;
   private ByteArrayWriter writer;

   public RollingFileWriter() throws IOException {
      this(Collections.emptyMap());
   }

   public RollingFileWriter(Map<String, String> properties) throws IOException {
      super(properties);
      this.backups = properties.containsKey("backups") ? Integer.parseInt(this.getStringValue("backups")) : -1;
      this.linkToLatest = properties.containsKey("latest") ? new DynamicPath(this.getStringValue("latest")) : null;
      List<FileTuple> files = this.getAllFileTuplesWithoutLinks(this.converter.getBackupSuffix());
      File latestFile = findLatestValidLogFile(this.path, files);
      if (this.backups >= 0) {
         deleteBackups(files, this.backups);
      }

      String fileName;
      boolean append;
      if (latestFile != null) {
         fileName = latestFile.getAbsolutePath();
         if (canBeContinued(fileName, this.policies)) {
            append = true;
         } else {
            fileName = this.path.resolve();
            append = false;
         }
      } else {
         fileName = this.path.resolve();
         append = false;
      }

      this.charset = this.getCharset();
      this.buffered = this.getBooleanValue("buffered");
      this.writingThread = this.getBooleanValue("writingthread");
      this.writer = this.createByteArrayWriterAndLinkLatest(fileName, append, this.buffered, this.charset);
   }

   @Override
   public void write(LogEntry logEntry) throws IOException {
      byte[] data = this.render(logEntry).getBytes(this.charset);
      if (this.writingThread) {
         this.internalWrite(data);
      } else {
         synchronized (this.writer) {
            this.internalWrite(data);
         }
      }
   }

   @Override
   public void flush() throws IOException {
      if (this.writingThread) {
         this.internalFlush();
      } else {
         synchronized (this.writer) {
            this.internalFlush();
         }
      }
   }

   @Override
   public void close() throws IOException, InterruptedException {
      if (this.writingThread) {
         this.internalClose();
      } else {
         synchronized (this.writer) {
            this.internalClose();
         }
      }
   }

   private void internalWrite(byte[] data) throws IOException {
      if (!canBeContinued(data, this.policies)) {
         this.writer.close();
         this.converter.close();
         String fileName = this.path.resolve();
         this.writer = this.createByteArrayWriterAndLinkLatest(fileName, false, this.buffered, this.charset);

         for (Policy policy : this.policies) {
            policy.reset();
         }

         if (this.backups >= 0) {
            deleteBackups(this.getAllFileTuplesWithoutLinks(this.converter.getBackupSuffix()), this.backups);
         }
      }

      byte[] convertedData = this.converter.write(data);
      this.writer.write(convertedData, 0, convertedData.length);
   }

   private void internalFlush() throws IOException {
      this.writer.flush();
   }

   private void internalClose() throws IOException, InterruptedException {
      this.writer.close();
      this.converter.close();
      this.converter.shutdown();
   }

   @IgnoreJRERequirement
   private List<FileTuple> getAllFileTuplesWithoutLinks(String backupSuffix) {
      List<FileTuple> files = this.path.getAllFiles(backupSuffix);
      if (this.linkToLatest != null && !RuntimeProvider.isAndroid()) {
         File fileLink = new File(this.linkToLatest.resolve()).getAbsoluteFile();
         Iterator<FileTuple> iterator = files.iterator();

         while (iterator.hasNext()) {
            if (fileLink.equals(iterator.next().getOriginal())) {
               iterator.remove();
               break;
            }
         }
      }

      return files;
   }

   @IgnoreJRERequirement
   private ByteArrayWriter createByteArrayWriterAndLinkLatest(String fileName, boolean append, boolean buffered, Charset charset) throws IOException {
      this.converter.open(fileName);
      ByteArrayWriter writer = createByteArrayWriter(fileName, append, buffered, false, false, charset);
      if (this.linkToLatest != null) {
         File logFile = new File(fileName);
         File linkFile = new File(this.linkToLatest.resolve());
         if (!RuntimeProvider.isAndroid()) {
            try {
               Path logPath = logFile.toPath();
               Path linkPath = linkFile.toPath();
               Files.deleteIfExists(linkPath);
               Files.createLink(linkPath, logPath);
            } catch (IOException var10) {
               InternalLogger.log(Level.ERROR, var10, "Failed to create link '" + linkFile + "'");
            }
         } else {
            InternalLogger.log(Level.WARN, "Cannot create link to latest log file on Android");
         }
      }

      return writer;
   }

   private static File findLatestValidLogFile(DynamicPath path, List<FileTuple> files) {
      for (FileTuple file : files) {
         if (file.getOriginal().isFile() && (file.getOriginal().equals(file.getBackup()) || !file.getBackup().isFile())) {
            File original = file.getOriginal();
            if (path.isValid(original)) {
               return original;
            }
         }
      }

      return null;
   }

   private static List<Policy> createPolicies(String property) {
      if (property != null && !property.isEmpty()) {
         if (RuntimeProvider.getProcessId() == Long.MIN_VALUE) {
            ServiceLoader.load(Policy.class);
         }

         return new dev.xhyrom.brigo.shadow.tinylog.configuration.ServiceLoader<>(Policy.class, String.class).createList(property);
      } else {
         return Collections.singletonList(new StartupPolicy(null));
      }
   }

   private static FileConverter createConverter(String property) {
      if (property != null && !property.isEmpty()) {
         if (RuntimeProvider.getProcessId() == Long.MIN_VALUE) {
            ServiceLoader.load(FileConverter.class);
         }

         FileConverter converter = new dev.xhyrom.brigo.shadow.tinylog.configuration.ServiceLoader<>(FileConverter.class).create(property);
         return (FileConverter)(converter == null ? new NopFileConverter() : converter);
      } else {
         return new NopFileConverter();
      }
   }

   private static boolean canBeContinued(String fileName, List<Policy> policies) {
      boolean result = true;

      for (Policy policy : policies) {
         result &= policy.continueExistingFile(fileName);
      }

      return result;
   }

   private static boolean canBeContinued(byte[] data, List<Policy> policies) {
      boolean result = true;

      for (Policy policy : policies) {
         result &= policy.continueCurrentFile(data);
      }

      return result;
   }

   private static void deleteBackups(List<FileTuple> files, int count) {
      for (int i = count; i < files.size(); i++) {
         files.get(i).delete();
      }
   }
}
