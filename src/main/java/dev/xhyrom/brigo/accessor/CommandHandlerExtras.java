package dev.xhyrom.brigo.accessor;

import dev.xhyrom.brigo.command.CommandSource;
import dev.xhyrom.brigo.shadow.brigadier.CommandDispatcher;
import net.minecraft.entity.player.EntityPlayerMP;
import org.jetbrains.annotations.NotNull;

public interface CommandHandlerExtras {
   void brigo$sendCommands(@NotNull EntityPlayerMP var1);

   CommandDispatcher<CommandSource> brigo$dispatcher();
}
