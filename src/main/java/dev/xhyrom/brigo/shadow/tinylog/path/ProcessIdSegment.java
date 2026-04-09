package dev.xhyrom.brigo.shadow.tinylog.path;

import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import dev.xhyrom.brigo.shadow.tinylog.runtime.Timestamp;

final class ProcessIdSegment implements Segment {
   private final String pid = Long.toString(RuntimeProvider.getProcessId());

   @Override
   public String getStaticText() {
      return this.pid;
   }

   @Override
   public boolean validateToken(String token) {
      return this.pid.equals(token);
   }

   @Override
   public String createToken(String prefix, Timestamp timestamp) {
      return this.pid;
   }
}
