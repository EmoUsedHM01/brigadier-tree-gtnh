package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

final class MethodNameToken implements Token {
   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singleton(LogEntryValue.METHOD);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      builder.append(logEntry.getMethodName());
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      statement.setString(index, logEntry.getMethodName());
   }
}
