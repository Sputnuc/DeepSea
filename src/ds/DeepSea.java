package ds;

import arc.Events;
import arc.Core;
import deepsea.gen.EntityRegistry;
import ds.content.ContentLoader;
import ds.content.DSSoundControl;
import ds.type.entities.Cable;
import ds.wprocesses.DSGlobalProcessHandler;
import ds.world.wproc.OrderManager;
import ds.world.wproc.CutsceneManager;
import ds.world.graphics.DSEnvRenderers;
import ds.world.wproc.CustomLogic;
import mindustry.Vars;
import mindustry.core.GameState;
import mindustry.game.EventType;
import mindustry.mod.*;

public class DeepSea extends Mod{
    public DeepSea(){
        ClassMap.classes.put("WorldProcessor", DSGlobalProcessHandler.class);
    }

    @Override
    public void loadContent(){
        EntityRegistry.register();

        ContentLoader.load();
        DSGlobalProcessHandler.load();
        DSEnvRenderers.init();
        Events.on(EventType.ClientLoadEvent.class, e -> {
            IconLoader.loadIcons();
            DSGlobalProcessHandler.init();
        });
    }

    @Override
    public void init() {
        Cable.load();
        CustomLogic.init();
        OrderManager.init();
        //DSMusicLoader.attach();
        if (!Vars.headless) {
            Events.on(EventType.ClientLoadEvent.class, e -> {
                Core.app.post(() -> {
                    if(Vars.ui == null || Vars.ui.hudGroup == null) return;
                    UI.init();
                    OrderManager.initClient();
                    CutsceneManager.initClient();
                    DSSetting.init();
                    DSSoundControl.install();
                });
            });
        }

        Events.run(EventType.Trigger.update, DSGlobalProcessHandler::update);

        Events.on(EventType.StateChangeEvent.class, e ->{
            if (e.from != GameState.State.menu && e.to == GameState.State.menu) {
                DSGlobalProcessHandler.resetProcesses();
            }
        });
    }
}