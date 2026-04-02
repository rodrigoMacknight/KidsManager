package com.mygdx.kidsmanager.domain;

public class Babysitter {
    public  String name;
    public  int age;
    public  int workHours;
    public  int salary;
    public  int efficiency;
    public boolean hired = false;
    public int stamina = 0;
    public BabysitterActor actor = null; // Visual representation in nursery

    public Babysitter(String name, int age, int workHours, int salary, int efficiency) {
        this.name = name;
        this.age = age;
        this.workHours = workHours;
        this.salary = salary;
        this.efficiency = efficiency;
        this.stamina = workHours  * efficiency;
    }


    public void resetStamina() {
        this.stamina = workHours  * efficiency;
    }
}
