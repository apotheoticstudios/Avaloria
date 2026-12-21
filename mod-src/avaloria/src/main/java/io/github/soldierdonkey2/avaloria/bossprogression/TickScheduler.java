package io.github.soldierdonkey2.avaloria.bossprogression;

import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

/** Runs tasks a number of server ticks later, at the end of that tick. Server thread only. */
public final class TickScheduler {
    private record Task(long due, Runnable action) {}

    private static final List<Task> TASKS = new ArrayList<>();
    private static long now;

    private TickScheduler() {}

    public static void schedule(int delayTicks, Runnable action) {
        TASKS.add(new Task(now + Math.max(0, delayTicks), action));
    }

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        List<Task> due = new ArrayList<>();
        TASKS.removeIf(task -> task.due <= now && due.add(task));
        now++;
        for (Task task : due) {
            try {
                task.action.run();
            } catch (Exception e) {
                Avaloria.LOGGER.error("[BossProgression] Scheduled task failed", e);
            }
        }
    }

    public static void onServerStopped(ServerStoppedEvent event) {
        TASKS.clear();
        now = 0;
    }
}
