package dev.xhyrom.brigo.shadow.tinylog.writers;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.util.Collection;

public interface Writer {
   Collection<LogEntryValue> getRequiredLogEntryValues();

   void write(LogEntry var1) throws Exception;

   void flush() throws Exception;

   void close() throws Exception;
}
