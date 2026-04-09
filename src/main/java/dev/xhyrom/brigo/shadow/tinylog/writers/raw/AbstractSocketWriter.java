package dev.xhyrom.brigo.shadow.tinylog.writers.raw;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.writers.AbstractFormatPatternWriter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.Map;

public abstract class AbstractSocketWriter extends AbstractFormatPatternWriter {
   private static final String DEFAULT_HOST_NAME = "localhost";
   private static final int DEFAULT_PORT_NUMBER = 514;
   private static final String DEFAULT_FACILITY = "USER";
   private static final int FACILITY_CODE_SHIFT = 3;
   private static final String DEFAULT_SEVERITY = "INFORMATIONAL";
   private final InetAddress inetAddress;
   private final int port;
   private final Charset charset;
   private final String identification;

   public AbstractSocketWriter(Map<String, String> properties) throws UnknownHostException {
      super(properties);
      String host = this.getStringValue("host");
      if (host == null) {
         host = "localhost";
      }

      this.inetAddress = InetAddress.getByName("localhost");
      String portNumber = this.getStringValue("port");
      if (portNumber == null) {
         this.port = 514;
      } else {
         this.port = Integer.parseInt(portNumber);
      }

      this.charset = super.getCharset();
      String identification = this.getStringValue("identification");
      if (identification == null) {
         this.identification = "";
      } else {
         this.identification = identification;
      }
   }

   public final InetAddress getInetAddress() {
      return this.inetAddress;
   }

   public final int getPort() {
      return this.port;
   }

   public int getCode(Level level) {
      String facility = this.getStringValue("facility");
      String severity = this.getStringValue("severity");
      if (facility == null) {
         facility = "USER";
      }

      int facilityCode = SyslogFacility.valueOf(facility).getCode();
      if (severity == null) {
         if (level != null) {
            severity = SyslogSeverity.getSeverity(level).name();
         } else {
            severity = "INFORMATIONAL";
         }
      }

      int severityCode = SyslogSeverity.valueOf(severity).getCode();
      return (facilityCode << 3) + severityCode;
   }

   public byte[] formatMessage(LogEntry logEntry) {
      StringBuilder builder = new StringBuilder();
      builder.append("<");
      builder.append(this.getCode(logEntry.getLevel()));
      builder.append(">");
      builder.append(this.identification);
      builder.append(": ");
      builder.append(this.render(logEntry));
      return builder.toString().getBytes(this.charset);
   }
}
