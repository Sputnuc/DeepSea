package ds.ai;

import mindustry.ai.UnitStance;

public class DSCommands {
    public static UnitStance submergeStance;

    public static void load(){
        submergeStance = new UnitStance("submerge", "down", null);
    }
}
