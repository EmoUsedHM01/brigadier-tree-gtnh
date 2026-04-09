package dev.xhyrom.brigo.compat;

import java.util.Collection;
import org.jetbrains.annotations.NotNull;

public interface CompatMod {
   @NotNull
   String identifier();

   Collection<String> commands();
}
