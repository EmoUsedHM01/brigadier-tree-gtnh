package dev.xhyrom.brigo.shadow.tinylog.throwable;

import java.util.List;

public interface ThrowableData {
   String getClassName();

   String getMessage();

   List<StackTraceElement> getStackTrace();

   ThrowableData getCause();
}
