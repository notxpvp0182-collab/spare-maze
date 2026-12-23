package com.ahmed.sparemaze.config;

/** Entity targeting settings shared by every Mace-related module. */
public class TargetingConfig {
    public enum Priority {
        CLOSEST("Closest"),
        LOWEST_HEALTH("Lowest Health"),
        CLOSEST_TO_CROSSHAIR("Closest To Crosshair");

        public final String label;

        Priority(String label) {
            this.label = label;
        }
    }

    public enum RotationBehavior {
        OFF("Off"),
        FACE_TARGET("Face Target"),
        FACE_THEN_RESTORE("Face Target, Then Restore");

        public final String label;

        RotationBehavior(String label) {
            this.label = label;
        }
    }

    /** How far (blocks, measured to the target's hitbox) automatic target search looks. */
    public double detectionRange = 3.0;
    /** Hard cap for any target, including the one under the crosshair. */
    public double maxTargetingRange = 4.5;
    /** Never exceed the reach the server grants the player (entity interaction range attribute). */
    public boolean clampToServerReach = true;
    /** When nothing is under the crosshair, pick an eligible entity in range automatically. */
    public boolean autoTargetSelection = true;
    public boolean targetPlayers = true;
    public boolean targetHostiles = true;
    public boolean targetPassives = false;
    public boolean requireLineOfSight = true;
    /** Do nothing when no eligible target exists (instead of swinging blindly). */
    public boolean requireTarget = true;
    public Priority priority = Priority.CLOSEST;
    public RotationBehavior rotation = RotationBehavior.OFF;
}
