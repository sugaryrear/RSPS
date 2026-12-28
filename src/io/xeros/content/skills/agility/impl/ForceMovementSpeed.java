package io.xeros.content.skills.agility.impl;

/**
 * ForceMovementSpeed
 *
 * Speed values for fluid force movement animations
 */
public enum ForceMovementSpeed {
    VERY_FAST(10),
    FAST(20),
    NORMAL(30),
    MODERATE(40),
    AVERAGE(50),
    SLOW(60),
    VERY_SLOW(100),
    ULTRA_SLOW(150),
    EXTREMELY_SLOW(200);

    private final int speed;

    ForceMovementSpeed(int speed) {
        this.speed = speed;
    }

    public int getSpeed() {
        return speed;
    }
}