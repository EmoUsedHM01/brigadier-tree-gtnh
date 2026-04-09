package dev.xhyrom.brigo.shadow.tinylog.converters;

import java.util.concurrent.ThreadFactory;

final class NamedDaemonThreadFactory implements ThreadFactory {
   private final String name;

   NamedDaemonThreadFactory(String name) {
      this.name = name;
   }

   @Override
   public Thread newThread(Runnable runnable) {
      Thread thread = new Thread(runnable);
      thread.setName(this.name);
      thread.setPriority(1);
      thread.setDaemon(true);
      return thread;
   }
}
