package trollmod.mod.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import trollmod.mod.TrollState;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        TrollState.updateClientState(client);

        if (TrollState.hasStarted && TrollState.stalkerActive && client.textRenderer != null) {
            int width = client.getWindow().getScaledWidth();
            int height = client.getWindow().getScaledHeight();

            String statusLine = (int) Math.round(TrollState.entityDistance) + " blocks | " + TrollState.stalkTimerSeconds + "s";

            context.fill(0, 0, width, 26, 0x88550000);
            context.fill(0, height - 36, width, height, 0x88550000);

            int titleX = (width - client.textRenderer.getWidth(TrollState.alertText)) / 2;
            context.drawTextWithShadow(client.textRenderer, TrollState.alertText, titleX, height / 2 - 28, 0xFFFF2222);

            int subX = (width - client.textRenderer.getWidth(statusLine)) / 2;
            context.drawTextWithShadow(client.textRenderer, statusLine, subX, height - 22, 0xFFFFAAAA);
        }
    }
}
