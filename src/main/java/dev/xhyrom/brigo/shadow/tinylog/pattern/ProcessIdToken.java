package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

final class ProcessIdToken implements Token {
   private final long pid = RuntimeProvider.getProcessId();
   private final String rendered = Long.toString(this.pid);

   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.emptySet();
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      builder.append(this.rendered);
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      statement.setLong(index, this.pid);
   }
}
