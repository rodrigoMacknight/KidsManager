package com.mygdx.kidsmanager;

/**
 * Centralized log toggles. Set any flag to true to enable that category's output.
 *
 * Categories:
 *   INDICATOR     — Kid action indicator start / complete / clear
 *   INDICATOR_ACT — ActionIndicator countdown internals (very verbose)
 *   QUEUE         — Player action queue add / remove / clear / dispatch
 *   ACTION        — Action dispatch and failure messages
 *   AI            — Babysitter autonomous AI decisions and urgency scoring
 *   HIRE          — Babysitter hire and kid-assignment events
 *   SAVE          — Save-game events
 *   LOAD          — Load-game events
 *   MENU          — Main menu button clicks and hover events
 *   UI            — Generic UI interactions (speed buttons, layout selectors, etc.)
 */
public class GameLog {

    // ── Toggle each category here ─────────────────────────────────────
    public static boolean INDICATOR     = false;
    public static boolean INDICATOR_ACT = false;
    public static boolean QUEUE         = false;
    public static boolean ACTION        = false;
    public static boolean AI            = false;
    public static boolean HIRE          = false;
    public static boolean SAVE          = false;
    public static boolean LOAD          = false;
    public static boolean MENU          = false;
    public static boolean UI            = false;
    // ─────────────────────────────────────────────────────────────────

    public static void indicator(String msg)    { if (INDICATOR)     System.out.println("[INDICATOR] "     + msg); }
    public static void indicatorAct(String msg) { if (INDICATOR_ACT) System.out.println("[INDICATOR-ACT] " + msg); }
    public static void queue(String msg)        { if (QUEUE)         System.out.println("[QUEUE] "         + msg); }
    public static void action(String msg)       { if (ACTION)        System.out.println("[ACTION] "        + msg); }
    public static void ai(String msg)           { if (AI)            System.out.println("[AI] "            + msg); }
    public static void hire(String msg)         { if (HIRE)          System.out.println("[HIRE] "          + msg); }
    public static void save(String msg)         { if (SAVE)          System.out.println("[SAVE] "          + msg); }
    public static void load(String msg)         { if (LOAD)          System.out.println("[LOAD] "          + msg); }
    public static void menu(String msg)         { if (MENU)          System.out.println("[MENU] "          + msg); }
    public static void ui(String msg)           { if (UI)            System.out.println("[UI] "            + msg); }
}
