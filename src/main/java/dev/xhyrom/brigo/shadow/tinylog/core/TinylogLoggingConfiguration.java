package dev.xhyrom.brigo.shadow.tinylog.core;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.Supplier;
import dev.xhyrom.brigo.shadow.tinylog.configuration.Configuration;
import dev.xhyrom.brigo.shadow.tinylog.configuration.ServiceLoader;
import dev.xhyrom.brigo.shadow.tinylog.format.MessageFormatter;
import dev.xhyrom.brigo.shadow.tinylog.provider.ContextProvider;
import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import dev.xhyrom.brigo.shadow.tinylog.runtime.Timestamp;
import dev.xhyrom.brigo.shadow.tinylog.writers.Writer;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public class TinylogLoggingConfiguration {
   public Collection<Writer>[][] createWriters(List<String> tags, Level minimumLevel, boolean writingThread) {
      if (RuntimeProvider.getProcessId() == Long.MIN_VALUE) {
         java.util.ServiceLoader.load(Writer.class);
      }

      Collection<Writer>[][] matrix = new Collection[tags.size() + 2][Level.values().length - 1];
      ServiceLoader<Writer> loader = new ServiceLoader<>(Writer.class, Map.class);
      Map<String, String> writerProperties = Configuration.getSiblings("writer");
      if (writerProperties.isEmpty()) {
         writerProperties = Collections.singletonMap("writer", RuntimeProvider.getDefaultWriter());
      }

      for (Entry<String, String> entry : writerProperties.entrySet()) {
         Map<String, String> configuration = Configuration.getChildren(entry.getKey());
         String tag = configuration.get("tag");
         Level level = ConfigurationParser.parse(configuration.get("level"), minimumLevel);
         if (level.ordinal() < minimumLevel.ordinal()) {
            level = minimumLevel;
         }

         String exception = Configuration.get("exception");
         if (exception != null && !configuration.containsKey("exception")) {
            configuration.put("exception", exception);
         }

         configuration.put("ID", entry.getKey());
         configuration.put("writingthread", Boolean.toString(writingThread));
         Writer writer = loader.create(entry.getValue(), configuration);
         if (writer != null) {
            if (tag == null || tag.isEmpty()) {
               for (int tagIndex = 0; tagIndex < matrix.length; tagIndex++) {
                  this.addWriter(writer, matrix, tagIndex, level);
               }
            } else if (tag.equals("-")) {
               this.addWriter(writer, matrix, 0, level);
            } else {
               String[] tagArray = tag.split(",");

               for (String tagArrayItem : tagArray) {
                  tagArrayItem = tagArrayItem.trim();
                  String[] tagLevelItem = tagArrayItem.split("@", 2);
                  Level currentLevel;
                  String currentTag;
                  if (tagLevelItem.length == 1) {
                     currentTag = tagArrayItem;
                     currentLevel = level;
                  } else {
                     currentTag = tagLevelItem[0].trim();
                     currentLevel = ConfigurationParser.parse(tagLevelItem[1].trim(), level);
                  }

                  if (!tagArrayItem.isEmpty()) {
                     this.addWriter(writer, matrix, tags.indexOf(currentTag) + 1, currentLevel);
                  }
               }
            }
         }
      }

      for (int tagIndex = 0; tagIndex < matrix.length; tagIndex++) {
         for (int levelIndex = 0; levelIndex < matrix[tagIndex].length; levelIndex++) {
            if (matrix[tagIndex][levelIndex] == null) {
               matrix[tagIndex][levelIndex] = Collections.emptyList();
            }
         }
      }

      return matrix;
   }

   protected void addWriter(Writer writer, Collection<Writer>[][] matrix, int tagIndex, Level level) {
      for (int levelIndex = level.ordinal(); levelIndex < Level.OFF.ordinal(); levelIndex++) {
         Collection<Writer> collection = matrix[tagIndex][levelIndex];
         if (collection == null) {
            collection = new ArrayList<>();
            matrix[tagIndex][levelIndex] = collection;
         }

         collection.add(writer);
      }
   }

   public Level calculateMinimumLevel(Level globalLevel, Map<String, Level> customLevels) {
      Level minimumLevel = globalLevel;

      for (Level level : customLevels.values()) {
         if (level.ordinal() < minimumLevel.ordinal()) {
            minimumLevel = level;
         }
      }

      return minimumLevel;
   }

   public Collection<LogEntryValue>[][] calculateRequiredLogEntryValues(Collection<Writer>[][] writers) {
      Collection<LogEntryValue>[][] logEntryValues = new Collection[writers.length][Level.values().length - 1];

      for (int tagIndex = 0; tagIndex < writers.length; tagIndex++) {
         for (int levelIndex = 0; levelIndex < Level.OFF.ordinal(); levelIndex++) {
            Set<LogEntryValue> values = EnumSet.noneOf(LogEntryValue.class);

            for (Writer writer : writers[tagIndex][levelIndex]) {
               values.addAll(writer.getRequiredLogEntryValues());
            }

            logEntryValues[tagIndex][levelIndex] = values;
         }
      }

      return logEntryValues;
   }

   public BitSet calculateFullStackTraceRequirements(Collection<LogEntryValue>[][] logEntryValues) {
      BitSet result = new BitSet(logEntryValues.length);

      for (int i = 0; i < logEntryValues.length; i++) {
         Collection<LogEntryValue> values = logEntryValues[i][Level.ERROR.ordinal()];
         if (values.contains(LogEntryValue.METHOD) || values.contains(LogEntryValue.FILE) || values.contains(LogEntryValue.LINE)) {
            result.set(i);
         }
      }

      return result;
   }

   public WritingThread createWritingThread(Collection<Writer>[][] matrix) {
      Collection<Writer> writers = getAllWriters(matrix);
      WritingThread thread = new WritingThread(writers);
      thread.start();
      return thread;
   }

   public static Collection<Writer> getAllWriters(Collection<Writer>[][] matrix) {
      Collection<Writer> writers = Collections.newSetFromMap(new IdentityHashMap<>());

      for (int i = 0; i < matrix.length; i++) {
         for (int j = 0; j < matrix[i].length; j++) {
            writers.addAll(matrix[i][j]);
         }
      }

      return writers;
   }

   public static LogEntry createLogEntry(
      StackTraceElement stackTraceElement,
      String tag,
      Level level,
      Throwable exception,
      MessageFormatter formatter,
      Object obj,
      Object[] arguments,
      Collection<LogEntryValue>[] requiredLogEntryValues,
      ContextProvider contextProvider
   ) {
      Collection<LogEntryValue> required = requiredLogEntryValues[level.ordinal()];
      Timestamp timestamp = RuntimeProvider.createTimestamp();
      Thread thread = required.contains(LogEntryValue.THREAD) ? Thread.currentThread() : null;
      Map<String, String> context = required.contains(LogEntryValue.CONTEXT) ? contextProvider.getMapping() : null;
      String className;
      String methodName;
      String fileName;
      int lineNumber;
      if (stackTraceElement == null) {
         className = null;
         methodName = null;
         fileName = null;
         lineNumber = -1;
      } else {
         className = stackTraceElement.getClassName();
         methodName = stackTraceElement.getMethodName();
         fileName = stackTraceElement.getFileName();
         lineNumber = stackTraceElement.getLineNumber();
      }

      String message;
      if (arguments != null && arguments.length != 0) {
         message = formatter.format((String)obj, arguments);
      } else {
         Object evaluatedObject = obj instanceof Supplier ? ((Supplier)obj).get() : obj;
         message = evaluatedObject == null ? null : evaluatedObject.toString();
      }

      return new LogEntry(timestamp, thread, context, className, methodName, fileName, lineNumber, tag, level, message, exception);
   }
}
