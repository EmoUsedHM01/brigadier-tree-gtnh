package dev.xhyrom.brigo.shadow.tinylog.writers.raw;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import java.io.IOException;
import java.net.Socket;
import java.util.Map;

public class TcpSocketWriter extends AbstractSocketWriter {
   private Socket socket = new Socket(this.getInetAddress(), this.getPort());

   public TcpSocketWriter(Map<String, String> properties) throws IOException {
      super(properties);
   }

   @Override
   public void write(LogEntry logEntry) throws IOException {
      byte[] message = this.formatMessage(logEntry);
      this.socket.getOutputStream().write(message);
   }

   @Override
   public void flush() throws Exception {
      this.socket.getOutputStream().flush();
   }

   @Override
   public void close() throws Exception {
      this.socket.close();
   }
}
