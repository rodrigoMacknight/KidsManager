package com.mygdx.kidsmanager.domain;

public class Actions {
    public boolean bath = false;
    public boolean play = false;
    public boolean food = false;
    public float money = 20000;

    public void takeBath() {
        if (bath) {
            bath = false;
            money -= 200;
            System.out.println("$-200");
        }
    }
    public void giveFood() {
        if (food) {
            food = false;
            money -= 200;
            System.out.println("$-200");
        }
    }
    public void playWith() {
        if (play) {
            play = false;
            money -= 200;
            System.out.println("$-200");
        }
    }

}
