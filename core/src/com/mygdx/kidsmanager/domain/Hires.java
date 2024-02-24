package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.mygdx.kidsmanager.Screen.KidsManagerLayout;

public class Hires {
    public  String name;
    public  int age;
    public  int workHours;
    public  int salary;
    public  int efficiency;
    public boolean hired = false;
    public int stamina = 0;

    public Hires(String name, int age, int workHours, int salary, int efficiency) {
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
