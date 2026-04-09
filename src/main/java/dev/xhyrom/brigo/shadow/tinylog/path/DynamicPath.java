package dev.xhyrom.brigo.shadow.tinylog.path;

import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import dev.xhyrom.brigo.shadow.tinylog.runtime.Timestamp;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public final class DynamicPath {
   private static final String DEFAULT_DATE_FORMAT_PATTERN = "yyyy-MM-dd_HH-mm-ss";
   private static final String DEFAULT_LOG_FILENAME = "log";
   private final List<Segment> segments;
   private final File folder;
   private final List<String> plainTexts;
   private final String suffix;

   public DynamicPath(String path) {
      String normalizedPath = path.replace('/', File.separatorChar);
      this.segments = new ArrayList<>();
      this.plainTexts = new ArrayList<>();
      String prefix = "";
      int start = 0;
      boolean token = false;

      for (int i = 0; i < normalizedPath.length(); i++) {
         char character = normalizedPath.charAt(i);
         if (character == '{') {
            if (token) {
               throw new IllegalArgumentException("Closing curly bracket is missing: '" + path + "'");
            }

            if (i > 0 && normalizedPath.charAt(i - 1) == '}') {
               throw new IllegalArgumentException("Two patterns must be separated by at least one character: '" + path + "'");
            }

            if (i > start) {
               if (prefix.isEmpty() && this.segments.isEmpty()) {
                  prefix = normalizedPath.substring(0, i);
               }

               String text = normalizedPath.substring(start, i);
               this.segments.add(new PlainTextSegment(text));
               this.plainTexts.add(text);
            }

            start = i + 1;
            token = true;
         } else if (character == '}') {
            if (!token) {
               throw new IllegalArgumentException("Opening curly bracket is missing: '" + path + "'");
            }

            this.segments.add(parseSegment(normalizedPath, normalizedPath.substring(start, i)));
            start = i + 1;
            token = false;
         }
      }

      if (token) {
         throw new IllegalArgumentException("Closing curly bracket is missing: '" + path + "'");
      } else {
         if (start < normalizedPath.length() - 1) {
            if (prefix.isEmpty() && this.segments.isEmpty()) {
               prefix = normalizedPath;
            }

            String text = normalizedPath.substring(start);
            int separator = Math.max(text.lastIndexOf(File.separatorChar), text.lastIndexOf(47));
            this.segments.add(new PlainTextSegment(text));
            this.plainTexts.add(text);
            this.suffix = separator == -1 ? text : text.substring(separator + 1);
         } else {
            this.suffix = "";
         }

         int separator = Math.max(prefix.lastIndexOf(File.separatorChar), prefix.lastIndexOf(47));
         this.folder = new File(separator == -1 ? "" : prefix.substring(0, separator)).getAbsoluteFile();
      }
   }

   public String resolve() {
      Timestamp timestamp = RuntimeProvider.createTimestamp();
      StringBuilder builder = new StringBuilder();

      for (Segment segment : this.segments) {
         builder.append(segment.createToken(builder.toString(), timestamp));
      }

      return builder.toString();
   }

   public List<FileTuple> getAllFiles(String backupSuffix) {
      List<FileTuple> tuples = new ArrayList<>();
      Collection<File> originals = backupSuffix == null ? new ArrayList<File>() : new HashSet<File>();
      this.collectFiles(this.folder, this.suffix, originals);
      if (backupSuffix != null) {
         Collection<File> backups = new ArrayList<>();
         this.collectFiles(this.folder, this.suffix + backupSuffix, backups);

         for (File backup : backups) {
            String path = backup.getAbsolutePath();
            File original = new File(path.substring(0, path.length() - backupSuffix.length()));
            tuples.add(new FileTuple(original, backup));
            originals.remove(original);
         }
      }

      for (File original : originals) {
         String path = original.getAbsolutePath();
         File backup = new File(backupSuffix == null ? path : path + backupSuffix);
         tuples.add(new FileTuple(original, backup));
      }

      Collections.sort(tuples, LastModifiedFileTupleComparator.INSTANCE);
      return tuples;
   }

   public boolean isValid(File file) {
      return this.isValid(file.getAbsolutePath(), 0, 0);
   }

   private void collectFiles(File folder, String suffix, Collection<File> found) {
      File[] files = folder.listFiles();
      if (files != null) {
         for (File file : files) {
            if (file.isDirectory()) {
               this.collectFiles(file, suffix, found);
            } else if (file.isFile() && file.getAbsolutePath().endsWith(suffix)) {
               int index = 0;

               for (String text : this.plainTexts) {
                  index = file.getAbsolutePath().indexOf(text, index);
                  if (index == -1) {
                     break;
                  }

                  index += text.length();
               }

               if (index >= 0) {
                  found.add(file.getAbsoluteFile());
               }
            }
         }
      }
   }

   private boolean isValid(String path, int pathPosition, int segmentIndex) {
      Segment segment = this.segments.get(segmentIndex);
      String expectedValue = segment.getStaticText();
      if (pathPosition == 0) {
         File file = new File(expectedValue == null ? "" : expectedValue).getAbsoluteFile();
         if (file.isDirectory()) {
            expectedValue = file.getAbsolutePath() + File.separator;
         } else {
            expectedValue = file.getAbsolutePath();
         }
      }

      if (expectedValue == null) {
         if (segmentIndex == this.segments.size() - 1) {
            return segment.validateToken(path.substring(pathPosition));
         } else {
            String nextValue = this.segments.get(segmentIndex + 1).getStaticText();

            for (int i = path.indexOf(nextValue, pathPosition); i >= 0; i = path.indexOf(nextValue, i + 1)) {
               if (segment.validateToken(path.substring(pathPosition, i)) && this.isValid(path, i, segmentIndex + 1)) {
                  return true;
               }
            }

            return false;
         }
      } else if (path.startsWith(expectedValue, pathPosition)) {
         return segmentIndex == this.segments.size() - 1
            ? pathPosition + expectedValue.length() == path.length()
            : this.isValid(path, pathPosition + expectedValue.length(), segmentIndex + 1);
      } else {
         return false;
      }
   }

   private static Segment parseSegment(String path, String token) {
      int separator = token.indexOf(58);
      String name;
      String parameter;
      if (separator == -1) {
         name = token.trim();
         parameter = null;
      } else {
         name = token.substring(0, separator).trim();
         parameter = token.substring(separator + 1).trim();
      }

      if ("date".equals(name)) {
         return new DateSegment(parameter == null ? "yyyy-MM-dd_HH-mm-ss" : parameter);
      } else if ("count".equals(name) && parameter == null) {
         return new CountSegment();
      } else if ("pid".equals(name) && parameter == null) {
         return new ProcessIdSegment();
      } else if ("dynamic".equals(name)) {
         return new DynamicSegment(parameter == null ? "log" : parameter);
      } else {
         throw new IllegalArgumentException("Invalid token '" + token + "' in '" + path + "'");
      }
   }
}
