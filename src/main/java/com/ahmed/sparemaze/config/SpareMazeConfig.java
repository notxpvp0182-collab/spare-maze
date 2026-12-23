package com.ahmed.sparemaze.config;

import java.util.LinkedHashMap;
import java.util.Map;

/** In-memory view of everything stored in the ".Spare Maze" folder. */
public class SpareMazeConfig {
    public static final int CURRENT_VERSION = 3;

    public int configVersion = CURRENT_VERSION;
    public Map<String, String> keybinds = new LinkedHashMap<>();

    public boolean masterEnable = true;
    public boolean notifications = false;
    public boolean debugMode = false;
    public boolean stateInformation = false;

    public PearlConfig pearl = new PearlConfig();
    public MaceConfig mace = new MaceConfig();
    public AxeConfig axe = new AxeConfig();
    public SpearConfig spear = new SpearConfig();
    public TargetingConfig targeting = new TargetingConfig();
}
