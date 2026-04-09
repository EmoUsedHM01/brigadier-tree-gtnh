package dev.xhyrom.brigo.command.serialization;

import dev.xhyrom.brigo.shadow.brigadier.arguments.ArgumentType;
import net.minecraft.network.PacketBuffer;

public interface ArgumentSerializer<T extends ArgumentType<?>> {
   void serializeToNetwork(T var1, PacketBuffer var2);

   T deserializeFromNetwork(PacketBuffer var1);
}
