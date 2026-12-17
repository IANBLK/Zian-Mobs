package com.ianblk.zianmobs.core;

/** Timed transitions of Zelvadia's state machine, without Minecraft so they can be tested: every state eventually leads back to GROUND. */
public final class ZelvadiaFlow {
    public static final int GROUND = 0, SLEEP = 1, WAKE = 2, TAKEOFF = 3, AIR = 4, LANDING = 5, DOWN_AIR = 6, CRASH = 7, STRUGGLE = 8, GET_UP = 9;
    public static final int WAKE_TICKS = 54, TAKEOFF_TICKS = 40, LANDING_MIN = 38, LANDING_MAX = 160, DOWN_MAX = 100, CRASH_TICKS = 29, STRUGGLE_TICKS = 60, GET_UP_TICKS = 34, STUCK_LIMIT = 100;
    private ZelvadiaFlow() {}

    /** Next state, or {@code state} itself when nothing changes. GROUND and SLEEP are decided by the AI (target, players nearby), not here. */
    public static int next(int state, int ticks, boolean onGround, boolean targetAlive, int airLimit, int stuck) {
        return switch (state) {
            case WAKE -> ticks >= WAKE_TICKS ? GROUND : state;
            case TAKEOFF -> ticks >= TAKEOFF_TICKS ? AIR : state;
            case AIR -> !targetAlive || ticks >= airLimit || stuck >= STUCK_LIMIT ? LANDING : state;
            case LANDING -> onGround && ticks >= LANDING_MIN || ticks >= LANDING_MAX ? GROUND : state;
            case DOWN_AIR -> onGround || ticks > DOWN_MAX ? CRASH : state;
            case CRASH -> ticks >= CRASH_TICKS ? STRUGGLE : state;
            case STRUGGLE -> ticks >= STRUGGLE_TICKS ? GET_UP : state;
            case GET_UP -> ticks >= GET_UP_TICKS ? GROUND : state;
            default -> state;
        };
    }
}
