package dev.xhyrom.brigo.shadow.tinylog.runtime;

abstract class AbstractJavaRuntime implements RuntimeDialect {
   @Override
   public String getDefaultWriter() {
      return "console";
   }
}
