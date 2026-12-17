package trollmod.mod;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class TrollState {
    public static boolean hasStarted = false;
    public static double entityDistance = 0.0;
    public static int stalkTimerSeconds = 19;
    public static boolean stalkerActive = false;
    public static String alertText = "";

    private static long lastTickTimeMs = 0L;

    public static void updateClientState(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) {
            hasStarted = false;
            entityDistance = 0.0;
            stalkTimerSeconds = 19;
            stalkerActive = false;
            alertText = "";
            return;
        }

        hasStarted = true;
        PlayerEntity self = client.player;

        long now = System.currentTimeMillis();
        if (lastTickTimeMs == 0L) {
            lastTickTimeMs = now;
        }

        List<Entity> nearby = client.world.getOtherEntities(
            self,
            self.getBoundingBox().expand(48.0),
            entity -> entity instanceof LivingEntity && entity.isAlive()
        );

        double closest = Double.MAX_VALUE;
        boolean foundTarget = false;

        for (Entity entity : nearby) {
            double dist = self.distanceTo(entity);
            if (dist < closest) {
                closest = dist;
                foundTarget = true;
            }
        }

        if (foundTarget) {
            entityDistance = Math.round(closest * 10.0) / 10.0;
            stalkerActive = true;

            if (now - lastTickTimeMs >= 1000L) {
                lastTickTimeMs = now;
                if (stalkTimerSeconds > 0) {
                    stalkTimerSeconds--;
                } else {
                    stalkTimerSeconds = 19;
                }
            }

            if (entityDistance <= 13.0) {
                alertText = "RUN";
            } else {
                alertText = "SOMETHING IS COMING...";
            }
        } else {
            entityDistance = 0.0;
            stalkerActive = false;
            stalkTimerSeconds = 19;
            alertText = "";
            lastTickTimeMs = now;
        }
    }
}
