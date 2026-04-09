package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

final class FileNameToken implements Token {
   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singleton(LogEntryValue.FILE);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      String fileName = logEntry.getFileName();
      if (fileName == null) {
         builder.append("<unknown>");
      } else {
         builder.append(fileName);
      }
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      statement.setString(index, logEntry.getFileName());
   }
}
