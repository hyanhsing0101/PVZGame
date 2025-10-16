package com.pvz.game.almanac;

import com.badlogic.gdx.utils.Array;

public class AlmanacData {

    public static Array<AlmanacEntry> getPlants() {
        Array<AlmanacEntry> plants = new Array<>();

        plants.add(new AlmanacEntry(
                "Sunflower",
                "images/plants/sunflower/sunflower1.png",
                "Sunflowers are essential for you to produce extra sun. Try planting as many as you can!",
                "plant"
        ));

        plants.add(new AlmanacEntry(
                "Peashooter",
                "images/plants/peashooter/peashooter1.png",
                "Peashooters are your first line of defense. They shoot peas at zombies.",
                "plant"
        ));

        plants.add(new AlmanacEntry(
                "Wall-nut",
                "images/plants/wallnut/wallnut1.png",
                "Wall-nuts have hard shells which you can use to protect your other plants.",
                "plant"
        ));

        plants.add(new AlmanacEntry(
                "Cherry Bomb",
                "images/plants/cherrybomb/cherrybomb1.png",
                "Cherry bombs can blow up all zombies in a large area. They explode after 3 seconds.",
                "plant"
        ));

        plants.add(new AlmanacEntry(
                "Snow Pea",
                "images/plants/snowpea/snowpea1.png",
                "Snow Peas shoot frozen peas that damage and slow down zombies.",
                "plant"
        ));

        plants.add(new AlmanacEntry(
                "Repeater",
                "images/plants/doublepea/doublepea1.png",
                "Repeaters fire two peas at a time. Double damage!",
                "plant"
        ));

        plants.add(new AlmanacEntry(
                "Potato Mine",
                "images/plants/potatomine/potatomine_armed.png",
                "Potato Mines are powerful, but they take time to arm themselves. Plant them in front of zombies!",
                "plant"
        ));

        plants.add(new AlmanacEntry(
                "Spikeweed",
                "images/plants/spikeweed/spikeweed1.png",
                "Spikeweeds can be planted on the ground to pop tires and damage zombies that step on them.",
                "plant"
        ));

        return plants;
    }

    public static Array<AlmanacEntry> getZombies() {
        Array<AlmanacEntry> zombies = new Array<>();

        zombies.add(new AlmanacEntry(
                "Normal Zombie",
                "images/zombies/normalzombie/walking/walking1.png",
                "This zombie loves brains. A basic zombie with low health and slow speed.",
                "zombie"
        ));

        zombies.add(new AlmanacEntry(
                "Conehead Zombie",
                "images/zombies/coneheadzombie/walking/walking1.png",
                "His traffic cone headwear makes him twice as tough as normal zombies.",
                "zombie"
        ));

        zombies.add(new AlmanacEntry(
                "Buckethead Zombie",
                "images/zombies/bucketheadzombie/walking/walking1.png",
                "His bucket helmet makes him extremely tough. Very high health!",
                "zombie"
        ));

        zombies.add(new AlmanacEntry(
                "Football Zombie",
                "images/zombies/footballzombie/walking/walking1.png",
                "Football Zombie is fast and tough. His speed makes him extremely dangerous!",
                "zombie"
        ));

        zombies.add(new AlmanacEntry(
                "Flag Zombie",
                "images/zombies/flagzombie/walking/walking1.png",
                "Flag Zombie signals the arrival of a huge wave of zombies. Be prepared!",
                "zombie"
        ));

        zombies.add(new AlmanacEntry(
                "Screen Door Zombie",
                "images/zombies/screendoorzombie/walking/walking1.png",
                "Screen Door Zombie uses a screen door as a shield to protect himself.",
                "zombie"
        ));

        return zombies;
    }
}