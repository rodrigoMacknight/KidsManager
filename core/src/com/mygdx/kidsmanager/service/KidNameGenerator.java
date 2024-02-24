package com.mygdx.kidsmanager.service;

import java.util.List;
import java.util.Random;

import static com.badlogic.gdx.math.MathUtils.random;

public class KidNameGenerator {
    static List<String> names = List.of("Jordan",
            "Liam", "Mason", "Ethan", "Logan", "Lucas", "Noah",
            "Aiden", "Caden", "Grayson", "Jackson", "Kayden", "Maddox",
            "Ryder", "Zane", "Zion", "Aria", "Ava", "Avery", "Chloe",
            "Ella", "Evelyn", "Grace", "Harper", "Lily", "Mia", "Nora", "Olivia",
            "Paisley", "Riley", "Savannah", "Scarlett", "Skylar", "Sophia", "Zoey",
            "XT4", "C3PO", "BB8", "C3PO", "BB8", "C3PO", "R2D2",
            "GN24", "GN25", "GN26", "GN27", "GN28", "GN29", "GN30", "GN31", "GN32", "GN33",
            "Xi", "Zing", "Zang", "Zong", "Zung", "Zeng", "Satoshi", "Nakamoto", "Vitalik", "Buterin",
            "Koko", "Lala", "Lulu", "Lili", "Lolo", "Lala",
            "GT500", "Ferrari", "Lamborghini", "Porsche", "Audi", "BMW", "Mercedes", "Jaguar",
            "Carpenter", "Plumber", "Electrician", "Mechanic", "Painter", "Gardener", "Chef", "Baker",
            "Doctor", "Nurse", "Surgeon", "Dentist", "Therapist", "Psychologist", "Psychiatrist", "Pharmacist",
            "Jupiter", "Mars", "Venus", "Saturn", "Neptune", "Uranus", "Pluto", "Mercury",
            "Satellite", "Rocket", "Astronaut", "Alien", "Comet", "Meteor", "Star", "Galaxy",
            "Hammer", "Screwdriver", "Wrench", "Pliers", "Saw", "Drill", "Tape", "Nail",
            "Lion", "Tiger", "Elephant", "Giraffe", "Zebra", "Monkey", "Kangaroo", "Koala",
            "Plux", "Zorg", "Korben", "Leeloo", "Ruby", "Sapphire", "Emerald", "Diamond",
            "Skate", "Skank", "Bro", "Charlie Brown Jr",
            "Steve Jobs"
            );

    public static String getRandomName() {
        // sort 0 or 1
        Random random = new Random();
        boolean twoNames = random.nextBoolean();

        String fullName;
        if (twoNames) {
            String n1 = names.get(random.nextInt(names.size()));
            String n2 = names.get(random.nextInt(names.size()));
            fullName = n1 + " " + n2 + " Musk";
        } else {
            fullName = names.get(random.nextInt(names.size())) + " Musk";
        }
       return fullName;

    }


}
