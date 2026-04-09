package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

final class ThreadNameToken implements Token {
   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singleton(LogEntryValue.THREAD);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      Thread thread = logEntry.getThread();
      builder.append(thread == null ? null : thread.getName());
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      Thread thread = logEntry.getThread();
      statement.setString(index, thread == null ? null : thread.getName());
   }
}
