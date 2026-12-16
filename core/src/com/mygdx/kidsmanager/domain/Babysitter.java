package com.mygdx.kidsmanager.domain;

import java.util.ArrayList;
import java.util.List;

public class Babysitter {
    public  String name;
    public  int age;
    public  int workHours;
    public  int salary;
    private final int baseSalary;
    public  int efficiency;
    public  String portraitFile;
    // Optional custom sprite paths: [down[], up[], left[], right[]], each [idle, walk0..walkN].
    // Null = use the default legacy hand-drawn sitter sprites.
    public  String[][] spritePaths = null;
    // Draw size for PixelLab sprites (-1 = use BabysitterActor default 97×129).
    public  float spriteDrawSize = -1f;
    // Visual character half-width within canvas for carry/approach positioning (-1 = use canvas half).
    public  float spriteVisualHalfWidth = -1f;
    // Pixels from canvas bottom to visual character's feet (0 for hand-drawn sprites).
    public  float spriteBottomPadding = 0f;
    public boolean hired = false;
    public int stamina = 0;
    public int permanentStaminaBonus = 0;  // PERFORMANCE_REVIEW bonus (persists across days)
    public int monthsWorked = 0;            // since hired
    public boolean blackmailed = false;     // BLACKMAIL_MATERIAL: already paid once this run
    public boolean unpaidLastMonth = false; // THICK_SKIN: the extra month was already used
    public BabysitterActor actor = null; // Visual representation in nursery
    public Kid currentTarget = null;     // Kid this babysitter is currently walking toward

    // Kids this babysitter is responsible for (no hard cap — player assigns via strategy tab)
    public List<Kid> assignedKids = new ArrayList<>();

    // Task toggles — what this babysitter will do for its assigned kids
    public boolean taskFeed  = true;
    public boolean taskBathe = true;
    public boolean taskSleep = true;
    public boolean taskSpank = true;

    public Babysitter(String name, int age, int workHours, int salary, int efficiency, String portraitFile) {
        this.name = name;
        this.age = age;
        this.workHours = workHours;
        this.salary = salary;
        this.baseSalary = salary;
        this.efficiency = efficiency;
        this.stamina = workHours * efficiency;
        this.portraitFile = portraitFile;
    }

    /** Babysitters are shared between runs: clears everything the last run changed. */
    public void resetForNewRun() {
        hired = false;
        salary = baseSalary;
        permanentStaminaBonus = 0;
        resetStamina();
        actor = null;
        currentTarget = null;
        assignedKids.clear();
        monthsWorked = 0;
        blackmailed = false;
        unpaidLastMonth = false;
        taskFeed = taskBathe = taskSleep = taskSpank = true;
    }

    public void assignKid(Kid kid) {
        if (!assignedKids.contains(kid)) {
            assignedKids.add(kid);
        }
    }

    public void unassignKid(Kid kid) {
        assignedKids.remove(kid);
    }

    /** Remove dead kids from assignment list. */
    public void cleanupAssignments() {
        assignedKids.removeIf(k -> k.dead);
    }

    public boolean hasStamina() {
        return stamina > 0;
    }

    public void useStamina() {
        stamina = Math.max(0, stamina - 1);
    }

    public void resetStamina() {
        this.stamina = workHours * efficiency + permanentStaminaBonus;
    }
}
