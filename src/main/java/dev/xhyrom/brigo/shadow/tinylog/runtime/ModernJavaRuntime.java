package dev.xhyrom.brigo.shadow.tinylog.runtime;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import java.lang.StackWalker.StackFrame;
import java.lang.management.ManagementFactory;
import java.util.Iterator;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Stream;
import org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement;

@IgnoreJRERequirement
final class ModernJavaRuntime extends AbstractJavaRuntime {
   private static final ModernJavaRuntime.ClassContextSecurityManager securityManager = new ModernJavaRuntime.ClassContextSecurityManager();
   private static final Timestamp startTime = new PreciseTimestamp(ManagementFactory.getRuntimeMXBean().getStartTime(), 0L);
   private final ProcessHandle currentProcess = getCurrentProcess();

   @Override
   public boolean isAndroid() {
      return false;
   }

   @Override
   public long getProcessId() {
      return this.currentProcess.pid();
   }

   @Override
   public Timestamp getStartTime() {
      return startTime;
   }

   @Override
   public String getCallerClassName(int depth) {
      Class<?>[] classes = securityManager.getClassContext();
      return classes.length > depth + 1 ? classes[depth + 1].getName() : null;
   }

   @Override
   public String getCallerClassName(String loggerClassName) {
      Class<?>[] classes = securityManager.getClassContext();
      int index = 0;

      while (index < classes.length && !loggerClassName.equals(classes[index++].getName())) {
      }

      while (index < classes.length) {
         String className = classes[index++].getName();
         if (!loggerClassName.equals(className)) {
            return className;
         }
      }

      return null;
   }

   @Override
   public StackTraceElement getCallerStackTraceElement(int depth) {
      StackFrame frame = StackWalker.getInstance().walk(new ModernJavaRuntime.FixedStackFrameExtractor(depth));
      return frame == null ? null : frame.toStackTraceElement();
   }

   @Override
   public StackTraceElement getCallerStackTraceElement(String loggerClassName) {
      StackFrame frame = StackWalker.getInstance().walk(new ModernJavaRuntime.DynamicStackFrameExtractor(loggerClassName));
      return frame == null ? null : frame.toStackTraceElement();
   }

   @Override
   public Timestamp createTimestamp() {
      return new PreciseTimestamp();
   }

   @Override
   public TimestampFormatter createTimestampFormatter(String pattern, Locale locale) {
      return new PreciseTimestampFormatter(pattern, locale);
   }

   private static ProcessHandle getCurrentProcess() {
      try {
         return (ProcessHandle)ProcessHandle.class.getDeclaredMethod("current").invoke(null);
      } catch (ReflectiveOperationException var1) {
         InternalLogger.log(Level.ERROR, var1, "Failed to receive the handle of the current process");
         return null;
      }
   }

   private static final class ClassContextSecurityManager extends SecurityManager {
      private ClassContextSecurityManager() {
      }

      @Override
      protected Class<?>[] getClassContext() {
         return super.getClassContext();
      }
   }

   @IgnoreJRERequirement
   private static final class DynamicStackFrameExtractor implements Function<Stream<StackFrame>, StackFrame> {
      private final String loggerClassName;

      private DynamicStackFrameExtractor(String loggerClassName) {
         this.loggerClassName = loggerClassName;
      }

      public StackFrame apply(Stream<StackFrame> stream) {
         Iterator<StackFrame> iterator = stream.iterator();

         while (iterator.hasNext() && !this.loggerClassName.equals(iterator.next().getClassName())) {
         }

         while (iterator.hasNext()) {
            StackFrame frame = iterator.next();
            if (!this.loggerClassName.equals(frame.getClassName())) {
               return frame;
            }
         }

         return null;
      }
   }

   @IgnoreJRERequirement
   private static final class FixedStackFrameExtractor implements Function<Stream<StackFrame>, StackFrame> {
      private final int index;

      private FixedStackFrameExtractor(int index) {
         this.index = index;
      }

      public StackFrame apply(Stream<StackFrame> stream) {
         return stream.skip(this.index).findFirst().orElse(null);
      }
   }
}
