package me.lucko.commodore.file;

import dev.xhyrom.brigo.shadow.brigadier.arguments.ArgumentType;

public interface ArgumentTypeParser {
   boolean canParse(String var1, String var2);

   ArgumentType<?> parse(String var1, String var2, TokenStream var3) throws ParseException;
}
