package fr.frostbreker.onetwentyone.leash;

/** An entity that can hold a big animal or a boat with four ropes. */
public interface LeashHolder {
    /** Called on every tick for each leash with four ropes. */
    void holdFourRopes();
}
