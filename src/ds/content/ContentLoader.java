package ds.content;

import deepsea.gen.EntityRegistry;
import ds.ai.DSCommands;
import ds.content.blocks.DSBlocksLoader;
import ds.content.items.DSItemLoader;
import ds.content.liquids.PiLiquids;
import ds.content.planets.DSPlanets;
import ds.content.planets.DSSectorPresets;
import ds.content.units.DSUnits;
import ds.wprocesses.CableProcess;
import ds.wprocesses.DSGlobalProcessHandler;
import ds.wprocesses.GlobalLightProcess;
import ds.wprocesses.UnitBarProcess;

public class ContentLoader {
    public static void load(){
        DSCommands.load();
        DSGlobalProcessHandler.addProcess(new CableProcess("Cable process"));
        DSGlobalProcessHandler.addProcess(new GlobalLightProcess("Global light process"));
        DSGlobalProcessHandler.addProcesses(new UnitBarProcess("UnitBar process"));
        Warheads.load();

        DSSounds.load();
        DSStatusEffects.load();
        DSAttributes.load();
        SchematicsLoader.load();
        DSBullets.load();
        DSItemLoader.load();

        PiLiquids.load();
        DSUnits.loadUnits();
        EntityRegistry.registerUnits();
        DSBlocksLoader.load();

        //end load
        DSPlanets.loadContent();
        DSSectorPresets.load();
        DSTechTree.load();
    }
}
