package ds.wprocesses;

import arc.Events;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.Vars;
import mindustry.game.EventType;

public class DSGlobalProcessHandler {

    public static Seq<GlobalProcess> processes = new Seq<>();

    public static void addProcesses(GlobalProcess... objects){
        processes.add(objects);
    }

    public static void addProcess(GlobalProcess process){
        processes.add(process);
    }

    public static void load(){
        Log.info("Deep sea. World processor loading. \n");
        for (GlobalProcess process : processes){
            process.load();
        }
    }

    public static void init(){
        Log.info("Deep sea. World processor initialization. \n");
        for (GlobalProcess process : processes){
            process.init();
        }

        Log.info("Deep sea. World processor -> visual updater starting");
        Events.run(EventType.Trigger.draw, ()->{
            for(GlobalProcess process : processes) {
                process.visualUpdate();
            }
        });
    }

    public static void update(){
        forceUpdate();
        if(Vars.world != null && Vars.state.isGame() && !Vars.state.isPaused() && !processes.isEmpty()){
            for(GlobalProcess procces : processes){
                procces.update();
            }
        }
    }

    public static void forceUpdate(){
        if(Vars.world != null && Vars.state.isGame() && !processes.isEmpty()){
            for(GlobalProcess procces : processes){
                procces.forceUpdate();
            }
        }
    }

    public static void resetProcesses(){
        for (GlobalProcess process : processes){
            process.reset();
        }
    }
}
