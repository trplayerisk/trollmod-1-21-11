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

        if (TrollState.hasStarted && client.textRenderer != null) {
            String line1 = "TrollMod v1 [Anti-Ghosting: ON]";
            String line2 = "En yakin: " + TrollState.entityDistance + "m | Hedef: " + TrollState.visibleTargets + " | Ghost fix: " + TrollState.hiddenOrGhostEntities;

            context.fill(6, 6, 255, 30, 0x90000000);
            context.drawTextWithShadow(client.textRenderer, line1, 10, 9, 0xFF55FF55);
            context.drawTextWithShadow(client.textRenderer, line2, 10, 19, 0xFFFFFFFF);
        }
    }
}
