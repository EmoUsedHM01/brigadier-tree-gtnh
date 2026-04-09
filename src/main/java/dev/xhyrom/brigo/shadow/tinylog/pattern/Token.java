package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;

public interface Token {
   Collection<LogEntryValue> getRequiredLogEntryValues();

   void render(LogEntry var1, StringBuilder var2);

   void apply(LogEntry var1, PreparedStatement var2, int var3) throws SQLException;
}
