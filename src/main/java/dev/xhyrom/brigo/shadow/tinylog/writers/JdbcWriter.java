package dev.xhyrom.brigo.shadow.tinylog.writers;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import dev.xhyrom.brigo.shadow.tinylog.pattern.FormatPatternParser;
import dev.xhyrom.brigo.shadow.tinylog.pattern.Token;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public final class JdbcWriter extends AbstractWriter {
   private static final String FIELD_PREFIX = "field.";
   private static final long MAX_BATCH_SIZE = 100L;
   private static final long MIN_RETRY_INTERVAL = 1000L;
   private final String url = this.getUrl();
   private final String user = this.getStringValue("user");
   private final String password = this.getStringValue("password");
   private final boolean reconnect = this.getBooleanValue("reconnect");
   private final boolean batch = this.getBooleanValue("batch");
   private final Object mutex = this.getBooleanValue("writingthread") ? null : new Object();
   private final String sql;
   private final List<Token> tokens;
   private final List<LogEntry> entries = new ArrayList<>();
   private Connection connection = connect(this.url, this.user, this.password);
   private PreparedStatement statement;
   private long lostCount;
   private long reconnectTimestamp;

   public JdbcWriter() throws NamingException, SQLException {
      this(Collections.emptyMap());
   }

   public JdbcWriter(Map<String, String> properties) throws NamingException, SQLException {
      super(properties);
      this.sql = renderSql(properties, this.connection.getMetaData().getIdentifierQuoteString());
      this.statement = this.connection.prepareStatement(this.sql);
      this.tokens = createTokens(properties);
   }

   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      Collection<LogEntryValue> values = EnumSet.noneOf(LogEntryValue.class);

      for (Token token : this.tokens) {
         values.addAll(token.getRequiredLogEntryValues());
      }

      return values;
   }

   @Override
   public void write(LogEntry logEntry) throws SQLException {
      if (this.mutex == null) {
         this.doWrite(logEntry);
      } else {
         synchronized (this.mutex) {
            this.doWrite(logEntry);
         }
      }
   }

   @Override
   public void flush() throws SQLException {
      if (this.batch) {
         if (this.mutex == null) {
            this.doFlush();
         } else {
            synchronized (this.mutex) {
               this.doFlush();
            }
         }
      }
   }

   @Override
   public void close() throws SQLException {
      if (this.mutex == null) {
         this.doClose();
      } else {
         synchronized (this.mutex) {
            this.doClose();
         }
      }
   }

   private void doWrite(LogEntry logEntry) throws SQLException {
      if (this.checkConnection()) {
         if (this.batch) {
            this.entries.add(logEntry);
         }

         try {
            this.applyLogEntry(logEntry);
         } catch (SQLException var4) {
            this.resetConnection();
            throw var4;
         }

         try {
            if (this.batch) {
               this.statement.addBatch();
               if (this.entries.size() >= 100L) {
                  this.statement.executeBatch();
                  this.entries.clear();
               }
            } else {
               this.statement.executeUpdate();
            }
         } catch (SQLException var3) {
            this.resetConnection();
            throw var3;
         }
      } else if (this.batch && this.entries.size() < 100L) {
         this.entries.add(logEntry);
      } else {
         this.lostCount++;
      }
   }

   private void doFlush() throws SQLException {
      if (this.entries.size() > 0) {
         try {
            this.statement.executeBatch();
            this.entries.clear();
         } catch (SQLException var2) {
            this.resetConnection();
            throw var2;
         }
      }
   }

   private void doClose() throws SQLException {
      try {
         if (this.batch) {
            this.doFlush();
         }
      } finally {
         if (!this.entries.isEmpty()) {
            this.lostCount = this.lostCount + this.entries.size();
         }

         if (this.lostCount > 0L) {
            InternalLogger.log(Level.ERROR, "Lost log entries due to broken database connection: " + this.lostCount);
         }

         if (this.connection != null) {
            this.connection.close();
         }
      }
   }

   private boolean checkConnection() {
      if (this.connection != null) {
         return true;
      } else if (System.currentTimeMillis() >= this.reconnectTimestamp) {
         long start = System.currentTimeMillis();

         try {
            this.connection = connect(this.url, this.user, this.password);
            this.statement = this.connection.prepareStatement(this.sql);
            if (!this.entries.isEmpty()) {
               for (LogEntry entry : this.entries) {
                  this.applyLogEntry(entry);
                  this.statement.addBatch();
               }

               this.statement.executeBatch();
               this.entries.clear();
            }

            if (this.lostCount > 0L) {
               InternalLogger.log(Level.ERROR, "Lost log entries due to broken database connection: " + this.lostCount);
               this.lostCount = 0L;
            }

            return true;
         } catch (NamingException var6) {
            long now = System.currentTimeMillis();
            this.reconnectTimestamp = now + Math.max(1000L, (now - start) * 2L);
            this.closeConnectionSilently();
            return false;
         } catch (SQLException var7) {
            long nowx = System.currentTimeMillis();
            this.reconnectTimestamp = nowx + Math.max(1000L, (nowx - start) * 2L);
            this.closeConnectionSilently();
            return false;
         }
      } else {
         return false;
      }
   }

   private void resetConnection() {
      if (this.reconnect) {
         this.closeConnectionSilently();
         this.statement = null;
         this.lostCount = this.batch ? 0L : 1L;
         this.reconnectTimestamp = 0L;
      }
   }

   private void closeConnectionSilently() {
      if (this.connection != null) {
         try {
            this.connection.close();
         } catch (SQLException var5) {
         } finally {
            this.connection = null;
         }
      }
   }

   private void applyLogEntry(LogEntry logEntry) throws SQLException {
      for (int i = 0; i < this.tokens.size(); i++) {
         this.tokens.get(i).apply(logEntry, this.statement, i + 1);
      }
   }

   private static Connection connect(String url, String user, String password) throws NamingException, SQLException {
      if (url.toLowerCase(Locale.ROOT).startsWith("java:")) {
         DataSource source = (DataSource)new InitialContext().lookup(url);
         return user == null ? source.getConnection() : source.getConnection(user, password);
      } else {
         return user == null ? DriverManager.getConnection(url) : DriverManager.getConnection(url, user, password);
      }
   }

   private String getUrl() {
      String url = this.getStringValue("url");
      if (url == null) {
         throw new IllegalArgumentException("URL is missing for JDBC writer");
      } else {
         return url;
      }
   }

   private static String getTable(Map<String, String> properties) {
      String table = properties.get("table");
      if (table == null) {
         throw new IllegalArgumentException("Name of database table is missing for JDBC writer");
      } else {
         return table;
      }
   }

   private static String renderSql(Map<String, String> properties, String quote) throws SQLException {
      StringBuilder builder = new StringBuilder();
      builder.append("INSERT INTO ");
      if (properties.get("schema") != null) {
         append(builder, properties.get("schema"), quote);
         builder.append(".");
      }

      append(builder, getTable(properties), quote);
      builder.append(" (");
      int count = 0;

      for (Entry<String, String> entry : properties.entrySet()) {
         String key = entry.getKey();
         if (key.toLowerCase(Locale.ROOT).startsWith("field.")) {
            String column = key.substring("field.".length());
            if (count++ != 0) {
               builder.append(", ");
            }

            append(builder, column, quote);
         }
      }

      builder.append(") VALUES (");

      for (int i = 0; i < count; i++) {
         if (i > 0) {
            builder.append(", ?");
         } else {
            builder.append("?");
         }
      }

      builder.append(")");
      return builder.toString();
   }

   private static void append(StringBuilder builder, String identifier, String quote) throws SQLException {
      if (identifier.indexOf(10) < 0 && identifier.indexOf(13) < 0) {
         if (" ".equals(quote)) {
            for (int i = 0; i < identifier.length(); i++) {
               char c = identifier.charAt(i);
               if (!Character.isLetterOrDigit(c) && c != '_' && c != '@' && c != '$' && c != '#') {
                  throw new SQLException("Illegal identifier: " + identifier);
               }
            }

            builder.append(identifier);
         } else {
            builder.append(quote).append(identifier.replace(quote, quote + quote)).append(quote);
         }
      } else {
         throw new SQLException("Identifier contains line breaks: " + identifier);
      }
   }

   private static List<Token> createTokens(Map<String, String> properties) {
      FormatPatternParser parser = new FormatPatternParser(properties.get("exception"));
      List<Token> tokens = new ArrayList<>();

      for (Entry<String, String> entry : properties.entrySet()) {
         if (entry.getKey().toLowerCase(Locale.ROOT).startsWith("field.")) {
            tokens.add(parser.parse(entry.getValue()));
         }
      }

      return tokens;
   }
}
