package com.blackclient.mod.events;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * High-accuracy rolling 1-second click counter for Left (LMB) and Right (RMB) CPS.
 */
public final class CpsTracker {
    private static final long WINDOW_NS = 1_000_000_000L;
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();

    private CpsTracker() {
    }

    public static void recordLeftClick() {
        synchronized (LEFT) {
            long now = System.nanoTime();
            LEFT.addLast(now);
            prune(LEFT, now);
        }
    }

    public static void recordRightClick() {
        synchronized (RIGHT) {
            long now = System.nanoTime();
            RIGHT.addLast(now);
            prune(RIGHT, now);
        }
    }

    public static int getLeftCps() {
        synchronized (LEFT) {
            prune(LEFT, System.nanoTime());
            return LEFT.size();
        }
    }

    public static int getRightCps() {
        synchronized (RIGHT) {
            prune(RIGHT, System.nanoTime());
            return RIGHT.size();
        }
    }

    private static void prune(Deque<Long> deque, long now) {
        while (!deque.isEmpty() && now - deque.peekFirst() > WINDOW_NS) {
            deque.pollFirst();
        }
    }
}
