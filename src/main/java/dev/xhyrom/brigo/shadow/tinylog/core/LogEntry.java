package dev.xhyrom.brigo.shadow.tinylog.core;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.runtime.Timestamp;
import java.util.Map;

public final class LogEntry {
   private final Timestamp timestamp;
   private final Thread thread;
   private final Map<String, String> context;
   private final String className;
   private final String methodName;
   private final String fileName;
   private final int lineNumber;
   private final String tag;
   private final Level level;
   private final String message;
   private final Throwable exception;

   public LogEntry(
      Timestamp timestamp,
      Thread thread,
      Map<String, String> context,
      String className,
      String methodName,
      String fileName,
      int lineNumber,
      String tag,
      Level level,
      String message,
      Throwable exception
   ) {
      this.timestamp = timestamp;
      this.thread = thread;
      this.context = context;
      this.className = className;
      this.methodName = methodName;
      this.fileName = fileName;
      this.lineNumber = lineNumber;
      this.tag = tag;
      this.level = level;
      this.message = message;
      this.exception = exception;
   }

   public Timestamp getTimestamp() {
      return this.timestamp;
   }

   public Thread getThread() {
      return this.thread;
   }

   public Map<String, String> getContext() {
      return this.context;
   }

   public String getClassName() {
      return this.className;
   }

   public String getMethodName() {
      return this.methodName;
   }

   public String getFileName() {
      return this.fileName;
   }

   public int getLineNumber() {
      return this.lineNumber;
   }

   public String getTag() {
      return this.tag;
   }

   public Level getLevel() {
      return this.level;
   }

   public String getMessage() {
      return this.message;
   }

   public Throwable getException() {
      return this.exception;
   }
}
