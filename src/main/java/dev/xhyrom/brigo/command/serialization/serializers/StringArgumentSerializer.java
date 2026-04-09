package dev.xhyrom.brigo.command.serialization.serializers;

import dev.xhyrom.brigo.command.serialization.ArgumentSerializer;
import dev.xhyrom.brigo.shadow.brigadier.arguments.StringArgumentType;
import net.minecraft.network.PacketBuffer;

public class StringArgumentSerializer implements ArgumentSerializer<StringArgumentType> {
   public void serializeToNetwork(StringArgumentType pArgument, PacketBuffer pBuffer) {
      pBuffer.writeVarIntToBuffer(pArgument.getType().ordinal());
   }

   public StringArgumentType deserializeFromNetwork(PacketBuffer pBuffer) {
      int ordinal = pBuffer.readVarIntFromBuffer();
      StringArgumentType.StringType[] values = StringArgumentType.StringType.values();
      StringArgumentType.StringType stringtype = ordinal >= 0 && ordinal < values.length ? values[ordinal] : StringArgumentType.StringType.GREEDY_PHRASE;
      switch (stringtype) {
         case SINGLE_WORD:
            return StringArgumentType.word();
         case QUOTABLE_PHRASE:
            return StringArgumentType.string();
         case GREEDY_PHRASE:
         default:
            return StringArgumentType.greedyString();
      }
   }
}
