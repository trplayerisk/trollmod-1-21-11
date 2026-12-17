package trollmod.mod;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class TrollState {
    public static boolean hasStarted = false;
    public static double entityDistance = 0.0;
    public static int visibleTargets = 0;
    public static int hiddenOrGhostEntities = 0;

    public static void updateClientState(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) {
            hasStarted = false;
            entityDistance = 0.0;
            visibleTargets = 0;
            hiddenOrGhostEntities = 0;
            return;
        }

        hasStarted = true;
        PlayerEntity self = client.player;

        List<Entity> nearby = client.world.getOtherEntities(
            self,
            self.getBoundingBox().expand(32.0),
            entity -> entity instanceof LivingEntity && entity.isAlive()
        );

        double closest = Double.MAX_VALUE;
        int visible = 0;
        int ghostCount = 0;

        for (Entity entity : nearby) {
            double dist = self.distanceTo(entity);
            if (dist < closest) {
                closest = dist;
            }

            boolean isGhost = entity.isInvisible() || entity.isInvisibleTo(self) || entity.isSpectator();
            if (isGhost) {
                ghostCount++;
                // Anti-ghosting: hayalet/gorunmez varliklarin konum ve gorsel durumunu tazele
                entity.setInvisible(false);
                entity.resetPosition();
            } else {
                visible++;
            }
        }

        entityDistance = (closest == Double.MAX_VALUE) ? 0.0 : Math.round(closest * 10.0) / 10.0;
        visibleTargets = visible;
        hiddenOrGhostEntities = ghostCount;
    }
}
