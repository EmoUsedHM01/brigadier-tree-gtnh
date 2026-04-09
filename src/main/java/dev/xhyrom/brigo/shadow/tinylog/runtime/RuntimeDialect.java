package dev.xhyrom.brigo.shadow.tinylog.runtime;

import java.util.Locale;

interface RuntimeDialect {
   boolean isAndroid();

   String getDefaultWriter();

   long getProcessId();

   Timestamp getStartTime();

   String getCallerClassName(int var1);

   String getCallerClassName(String var1);

   StackTraceElement getCallerStackTraceElement(int var1);

   StackTraceElement getCallerStackTraceElement(String var1);

   Timestamp createTimestamp();

   TimestampFormatter createTimestampFormatter(String var1, Locale var2);
}
