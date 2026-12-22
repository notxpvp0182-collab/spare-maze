package com.ahmed.sparemaze.config;

import java.util.LinkedHashMap;
import java.util.Map;

public class SpareMazeConfig {
    public int configVersion = 2;
    public Map<String, String> keybinds = new LinkedHashMap<>();

    public boolean masterEnable = true;
    public boolean notifications = false;
    public boolean debugMode = false;
    public boolean predictionDiagnostics = false;
    public boolean stateInformation = false;
    public boolean safeMode = true;

    public PearlConfig pearl = new PearlConfig();
    public MaceConfig mace = new MaceConfig();
    public AxeConfig axe = new AxeConfig();
    public SpearConfig spear = new SpearConfig();
}
