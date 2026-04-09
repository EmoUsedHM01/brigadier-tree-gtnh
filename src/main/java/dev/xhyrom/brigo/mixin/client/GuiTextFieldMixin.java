package dev.xhyrom.brigo.mixin.client;

import dev.xhyrom.brigo.accessor.GuiTextFieldExtras;
import java.util.function.BiFunction;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiTextField.class)
public abstract class GuiTextFieldMixin implements GuiTextFieldExtras {
   @Shadow(remap = false)
   private String field_146216_j; // text
   @Shadow(remap = false)
   private FontRenderer field_146211_a; // fontRendererInstance
   @Shadow(remap = false)
   public int field_146209_f; // xPosition
   @Shadow(remap = false)
   public int field_146210_g; // yPosition
   @Shadow(remap = false)
   private int field_146218_h; // width
   @Shadow(remap = false)
   private int field_146219_i; // height
   @Shadow(remap = false)
   private int field_146224_r; // cursorPosition
   @Shadow(remap = false)
   private int field_146225_q; // lineScrollOffset
   @Shadow(remap = false)
   private int field_146223_s; // selectionEnd
   @Shadow(remap = false)
   private boolean field_146213_o; // isFocused
   @Shadow(remap = false)
   private int field_146214_l; // cursorCounter
   @Shadow(remap = false)
   private boolean field_146226_p; // isEnabled
   @Shadow(remap = false)
   private int field_146222_t; // enabledColor
   @Shadow(remap = false)
   private int field_146221_u; // disabledColor
   @Shadow(remap = false)
   private boolean field_146215_m; // enableBackgroundDrawing

   @Unique
   private String brigo$currentSuggestion;
   @Unique
   private BiFunction<String, Integer, String> brigo$textFormatter = new BiFunction<String, Integer, String>() {
      @Override
      public String apply(String text, Integer pos) {
         return text;
      }
   };

   @Shadow(remap = false)
   public abstract boolean func_146176_q(); // getVisible

   @Shadow(remap = false)
   public abstract boolean func_146181_i(); // getEnableBackgroundDrawing

   @Shadow(remap = false)
   public abstract int func_146208_g(); // getMaxStringLength

   @Shadow(remap = false)
   protected abstract void func_146188_c(int startX, int startY, int endX, int endY); // drawCursorVertical

   @Inject(method = "func_146194_f", at = @At("HEAD"), cancellable = true)
   private void renderCustomTextBox(CallbackInfo ci) {
      if (!this.func_146176_q()) {
         ci.cancel();
         return;
      }

      this.brigo$renderBackground();

      int textColor = this.field_146226_p ? this.field_146222_t : this.field_146221_u;
      int cursorPos = this.field_146224_r - this.field_146225_q;
      int selEnd = this.field_146223_s - this.field_146225_q;
      int innerWidth = this.field_146215_m ? this.field_146218_h - 8 : this.field_146218_h;
      String visibleText = this.field_146211_a.trimStringToWidth(this.field_146216_j.substring(this.field_146225_q), innerWidth);
      boolean shouldShowCursor = cursorPos >= 0 && cursorPos <= visibleText.length();
      boolean showBlinkingCursor = this.field_146213_o && this.field_146214_l / 6 % 2 == 0 && shouldShowCursor;
      int textX = this.field_146215_m ? this.field_146209_f + 4 : this.field_146209_f;
      int textY = this.field_146215_m ? this.field_146210_g + (this.field_146219_i - 8) / 2 : this.field_146210_g;
      int renderX = textX;
      selEnd = Math.min(selEnd, visibleText.length());

      if (!visibleText.isEmpty()) {
         String textBeforeCursor = shouldShowCursor ? visibleText.substring(0, cursorPos) : visibleText;
         renderX = this.field_146211_a.drawStringWithShadow(this.brigo$textFormatter.apply(textBeforeCursor, this.field_146225_q), textX, textY, textColor);
      }

      boolean isAtEnd = this.field_146224_r < this.field_146216_j.length() || this.field_146216_j.length() >= this.func_146208_g();
      int cursorX = shouldShowCursor ? (isAtEnd ? renderX - 1 : renderX) : (cursorPos > 0 ? textX + this.field_146218_h : textX);

      if (!visibleText.isEmpty() && shouldShowCursor && cursorPos < visibleText.length()) {
         this.field_146211_a.drawStringWithShadow(this.brigo$textFormatter.apply(visibleText.substring(cursorPos), this.field_146225_q), renderX, textY, textColor);
      }

      if (!isAtEnd && this.brigo$currentSuggestion != null) {
         this.field_146211_a.drawStringWithShadow(this.brigo$currentSuggestion, cursorX - 1, textY, -8355712);
      }

      if (showBlinkingCursor) {
         if (isAtEnd) {
            Gui.drawRect(cursorX, textY - 1, cursorX + 1, textY + 1 + this.field_146211_a.FONT_HEIGHT, -3092272);
         } else {
            this.field_146211_a.drawStringWithShadow("_", cursorX, textY, textColor);
         }
      }

      if (selEnd != cursorPos) {
         int selectionX = textX + this.field_146211_a.getStringWidth(visibleText.substring(0, selEnd));
         this.func_146188_c(cursorX, textY - 1, selectionX - 1, textY + 1 + this.field_146211_a.FONT_HEIGHT);
      }

      ci.cancel();
   }

   @Unique
   private void brigo$renderBackground() {
      if (this.func_146181_i()) {
         Gui.drawRect(
            this.field_146209_f - 1,
            this.field_146210_g - 1,
            this.field_146209_f + this.field_146218_h + 1,
            this.field_146210_g + this.field_146219_i + 1,
            -6250336
         );
         Gui.drawRect(
            this.field_146209_f, this.field_146210_g, this.field_146209_f + this.field_146218_h, this.field_146210_g + this.field_146219_i, -16777216
         );
      }
   }

   @Unique
   @Override
   public void brigo$suggestion(@Nullable String suggestion) {
      this.brigo$currentSuggestion = suggestion;
   }

   @Unique
   @Override
   public void brigo$textFormatter(BiFunction<String, Integer, String> formatter) {
      this.brigo$textFormatter = formatter;
   }

   @Unique
   @Override
   public int brigo$screenX(int position) {
      return position > this.field_146216_j.length()
         ? this.field_146209_f
         : this.field_146209_f + this.field_146211_a.getStringWidth(this.field_146216_j.substring(0, position));
   }
}
