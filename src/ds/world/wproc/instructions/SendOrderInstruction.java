package ds.world.wproc.instructions;

import arc.util.Time;
import ds.world.wproc.OrderManager;
import mindustry.logic.LExecutor;

public class SendOrderInstruction implements LExecutor.LInstruction {
    private final int targetTeamId;
    private final String message;
    private float nextAllowedTime;

    public SendOrderInstruction(int targetTeamId, String message){
        this.targetTeamId = targetTeamId;
        this.message = message;
    }

    @Override
    public void run(LExecutor executor){
        if(executor.team == null || Time.time < nextAllowedTime) return;
        OrderManager.send(executor.team, targetTeamId, message);
        nextAllowedTime = Time.time + 60f;
    }
}

