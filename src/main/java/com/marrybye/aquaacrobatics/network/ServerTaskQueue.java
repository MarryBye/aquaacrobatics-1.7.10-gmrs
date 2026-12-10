package com.marrybye.aquaacrobatics.network;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * 1.7.10 has no {@code MinecraftServer#addScheduledTask} and SimpleNetworkWrapper runs its handlers straight on the
 * netty event loop, so anything that touches the world (block lookups, chunk access) has to be moved onto the server
 * thread first.
 */
public final class ServerTaskQueue {

    private static final Queue<Runnable> TASKS = new ConcurrentLinkedQueue<>();
    private static boolean registered;

    private ServerTaskQueue() {}

    public static void register() {

        if (registered) {

            return;
        }

        registered = true;
        FMLCommonHandler.instance()
            .bus()
            .register(new ServerTaskQueue.Handler());
    }

    public static void schedule(Runnable task) {

        TASKS.add(task);
    }

    public static class Handler {

        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent event) {

            if (event.phase != TickEvent.Phase.END) {

                return;
            }

            Runnable task;
            while ((task = TASKS.poll()) != null) {

                task.run();
            }
        }
    }
}
