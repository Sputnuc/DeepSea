package ds.world.wproc.instructions;

import arc.util.Time;
import ds.world.wproc.OrderManager;
import mindustry.logic.LExecutor;

public class ResetOrdersInstruction implements LExecutor.LInstruction {
    private final int targetTeamId;
    private float nextAllowedTime;

    public ResetOrdersInstruction(){
        this(-1);
    }

    public ResetOrdersInstruction(int targetTeamId){
        this.targetTeamId = targetTeamId;
    }

    @Override
    public void run(LExecutor executor){
        if(Time.time < nextAllowedTime) return;
        if(targetTeamId < 0){
            OrderManager.resetAllOrders();
        }else{
            OrderManager.resetTeamOrders(targetTeamId);
        }
        nextAllowedTime = Time.time + 60f;
    }
}
