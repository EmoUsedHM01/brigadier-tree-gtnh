package dev.xhyrom.brigo.shadow.tinylog.runtime;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import java.lang.management.ManagementFactory;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Locale;
import org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement;
// sun.reflect.Reflection removed in modern JDKs - using fallback

public final class LegacyJavaRuntime extends AbstractJavaRuntime {
   private static final Timestamp startTime = new LegacyTimestamp(ManagementFactory.getRuntimeMXBean().getStartTime());
   private final boolean hasSunReflection = verifySunReflection();
   private final Method stackTraceElementGetter = getStackTraceElementGetter();

   @Override
   public boolean isAndroid() {
      return false;
   }

   @Override
   public long getProcessId() {
      String name = ManagementFactory.getRuntimeMXBean().getName();

      try {
         return Long.parseLong(name.substring(0, name.indexOf(64)));
      } catch (NumberFormatException var3) {
         InternalLogger.log(Level.ERROR, "Illegal process ID: " + name.substring(0, name.indexOf(64)));
         return -1L;
      } catch (IndexOutOfBoundsException var4) {
         InternalLogger.log(Level.ERROR, "Name of virtual machine does not contain a process ID: " + name);
         return -1L;
      }
   }

   @Override
   public Timestamp getStartTime() {
      return startTime;
   }

   @IgnoreJRERequirement
   @Override
   public String getCallerClassName(int depth) {
      return this.getCallerStackTraceElement(depth + 1).getClassName();
   }

   @Override
   public String getCallerClassName(String loggerClassName) {
      StackTraceElement element = this.getCallerStackTraceElement(loggerClassName);
      return element == null ? null : element.getClassName();
   }

   @Override
   public StackTraceElement getCallerStackTraceElement(int depth) {
      if (this.stackTraceElementGetter != null) {
         try {
            return (StackTraceElement)this.stackTraceElementGetter.invoke(new Throwable(), depth);
         } catch (IllegalAccessException var3) {
            InternalLogger.log(Level.ERROR, var3, "Failed getting single stack trace element from throwable");
         } catch (InvocationTargetException var4) {
            InternalLogger.log(Level.ERROR, var4.getTargetException(), "Failed getting single stack trace element from throwable");
         }
      }

      return new Throwable().getStackTrace()[depth];
   }

   @Override
   public StackTraceElement getCallerStackTraceElement(String loggerClassName) {
      StackTraceElement[] trace = new Throwable().getStackTrace();
      int index = 0;

      while (index < trace.length && !loggerClassName.equals(trace[index].getClassName())) {
         index++;
      }

      while (index < trace.length && loggerClassName.equals(trace[index].getClassName())) {
         index++;
      }

      return index < trace.length ? trace[index] : null;
   }

   @Override
   public Timestamp createTimestamp() {
      return new LegacyTimestamp();
   }

   @Override
   public TimestampFormatter createTimestampFormatter(String pattern, Locale locale) {
      return new LegacyTimestampFormatter(pattern, locale);
   }

   @IgnoreJRERequirement
   private static boolean verifySunReflection() {
      try {
         return false; // sun.reflect.Reflection not available
      } catch (NoClassDefFoundError var1) {
         return false;
      } catch (NoSuchMethodError var2) {
         return false;
      } catch (UnsatisfiedLinkError var3) {
         return false;
      } catch (Exception var4) {
         return false;
      }
   }

   private static Method getStackTraceElementGetter() {
      try {
         Method method = Throwable.class.getDeclaredMethod("getStackTraceElement", int.class);
         method.setAccessible(true);
         StackTraceElement stackTraceElement = (StackTraceElement)method.invoke(new Throwable(), 0);
         return LegacyJavaRuntime.class.getName().equals(stackTraceElement.getClassName()) ? method : null;
      } catch (Exception var2) {
         return null;
      }
   }
}
