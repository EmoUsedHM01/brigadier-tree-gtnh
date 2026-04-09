package dev.xhyrom.brigo.shadow.tinylog.core;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import dev.xhyrom.brigo.shadow.tinylog.writers.Writer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class WritingThread extends Thread {
   private static final String THREAD_NAME = "tinylog-WritingThread";
   private final Object mutex = new Object();
   private final Collection<Writer> writers;
   private List<WritingThread.Task> tasks;

   WritingThread(Collection<Writer> writers) {
      this.writers = writers;
      this.tasks = new ArrayList<>();
      this.setName("tinylog-WritingThread");
      this.setPriority(1);
      this.setDaemon(true);
   }

   @Override
   public void run() {
      Collection<Writer> writers = new ArrayList<>(1);

      while (true) {
         for (WritingThread.Task task : this.receiveTasks()) {
            if (task == WritingThread.Task.POISON) {
               this.close();
               return;
            }

            this.write(writers, task);
         }

         this.flush(writers);
         writers.clear();
      }
   }

   public void add(Writer writer, LogEntry logEntry) {
      WritingThread.Task task = new WritingThread.Task(writer, logEntry);
      synchronized (this.mutex) {
         this.tasks.add(task);
         this.mutex.notify();
      }
   }

   public void shutdown() {
      synchronized (this.mutex) {
         this.tasks.add(WritingThread.Task.POISON);
         this.mutex.notify();
      }
   }

   private List<WritingThread.Task> receiveTasks() {
      synchronized (this.mutex) {
         while (this.tasks.isEmpty()) {
            try {
               this.mutex.wait();
            } catch (InterruptedException var4) {
               return Collections.emptyList();
            }
         }

         List<WritingThread.Task> currentTasks = this.tasks;
         this.tasks = new ArrayList<>();
         return currentTasks;
      }
   }

   private void write(Collection<Writer> writers, WritingThread.Task task) {
      try {
         Writer writer = task.writer;
         writer.write(task.logEntry);
         if (!writers.contains(writer)) {
            writers.add(writer);
         }
      } catch (Exception var4) {
         InternalLogger.log(Level.ERROR, var4, "Failed to write log entry '" + task.logEntry.getMessage() + "'");
      }
   }

   private void flush(Collection<Writer> writers) {
      for (Writer writer : writers) {
         try {
            writer.flush();
         } catch (Exception var5) {
            InternalLogger.log(Level.ERROR, var5, "Failed to flush writer");
         }
      }
   }

   private void close() {
      for (Writer writer : this.writers) {
         try {
            writer.close();
         } catch (Exception var4) {
            InternalLogger.log(Level.ERROR, var4, "Failed to close writer");
         }
      }
   }

   private static final class Task {
      private static final WritingThread.Task POISON = null;
      private final Writer writer;
      private final LogEntry logEntry;

      Task(Writer writer, LogEntry logEntry) {
         this.writer = writer;
         this.logEntry = logEntry;
      }
   }
}
