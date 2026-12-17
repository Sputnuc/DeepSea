package ds.world.wproc.instructions;

import arc.util.Time;
import ds.world.wproc.OrderManager;
import mindustry.logic.LExecutor;

public class ResetOrdersInstruction implements LExecutor.LInstruction {
    private final int targetTeamId;
    private final int resetMode;
    private final int keepCount;
    private float nextAllowedTime;

    public ResetOrdersInstruction(){
        this(0, -1, 1);
    }

    public ResetOrdersInstruction(int targetTeamId){
        this(targetTeamId < 0 ? 0 : 1, targetTeamId, 1);
    }

    public ResetOrdersInstruction(int resetMode, int targetTeamId, int keepCount){
        this.resetMode = resetMode;
        this.targetTeamId = targetTeamId;
        this.keepCount = keepCount;
    }

    @Override
    public void run(LExecutor executor){
        if(Time.time < nextAllowedTime) return;
        if(resetMode == 0){
            OrderManager.resetAllOrders();
        }else if(resetMode == 1){
            OrderManager.resetTeamOrders(targetTeamId);
        }else if(resetMode == 2){
            OrderManager.resetSenderOrders(targetTeamId);
        }else{
            OrderManager.resetKeepLatest(targetTeamId, keepCount);
        }
        nextAllowedTime = Time.time + 60f;
    }
}
