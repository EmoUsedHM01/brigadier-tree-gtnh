package dev.xhyrom.brigo.accessor;

import java.util.function.BiFunction;
import org.jetbrains.annotations.Nullable;

public interface GuiTextFieldExtras {
   void brigo$suggestion(@Nullable String var1);

   void brigo$textFormatter(BiFunction<String, Integer, String> var1);

   int brigo$screenX(int var1);
}
