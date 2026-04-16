package com.mygdx.kidsmanager.domain;

import java.util.ArrayList;
import java.util.List;

public class Babysitter {
    public  String name;
    public  int age;
    public  int workHours;
    public  int salary;
    public  int efficiency;
    public  String portraitFile;
    public boolean hired = false;
    public int stamina = 0;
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
        this.efficiency = efficiency;
        this.stamina = workHours * efficiency;
        this.portraitFile = portraitFile;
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
        this.stamina = workHours * efficiency;
    }
}
