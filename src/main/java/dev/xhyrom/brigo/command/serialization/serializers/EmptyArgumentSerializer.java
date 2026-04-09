package dev.xhyrom.brigo.command.serialization.serializers;

import dev.xhyrom.brigo.command.serialization.ArgumentSerializer;
import dev.xhyrom.brigo.shadow.brigadier.arguments.ArgumentType;
import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;

public class EmptyArgumentSerializer<T extends ArgumentType<?>> implements ArgumentSerializer<T> {
   private final Supplier<T> constructor;

   public EmptyArgumentSerializer(Supplier<T> pConstructor) {
      this.constructor = pConstructor;
   }

   @Override
   public void serializeToNetwork(T pArgument, PacketBuffer pBuffer) {
   }

   @Override
   public T deserializeFromNetwork(PacketBuffer pBuffer) {
      return this.constructor.get();
   }
}
