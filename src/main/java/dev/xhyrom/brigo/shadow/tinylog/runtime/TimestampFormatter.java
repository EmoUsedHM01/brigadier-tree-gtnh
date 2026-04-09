package dev.xhyrom.brigo.shadow.tinylog.runtime;

public interface TimestampFormatter {
   boolean isValid(String var1);

   String format(Timestamp var1);
}
