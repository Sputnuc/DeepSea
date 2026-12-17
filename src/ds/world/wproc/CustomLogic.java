package ds.world.wproc;

import ds.world.wproc.statemets.UCUnlockStatement;
import ds.world.wproc.statemets.SendOrderStatement;
import ds.world.wproc.statemets.ResetOrdersStatement;
import ds.world.wproc.statemets.FlushOrderStatement;
import mindustry.gen.LogicIO;
import mindustry.logic.LAssembler;

public class CustomLogic {
    public static void init(){
        LAssembler.customParsers.put("unlockcontent", UCUnlockStatement::new);
        LogicIO.allStatements.addUnique(UCUnlockStatement::new);
        LAssembler.customParsers.put("sendorder", SendOrderStatement::new);
        LogicIO.allStatements.addUnique(SendOrderStatement::new);
        LAssembler.customParsers.put("resetorders", ResetOrdersStatement::new);
        LogicIO.allStatements.addUnique(ResetOrdersStatement::new);
        LAssembler.customParsers.put("flushorder", FlushOrderStatement::new);
        LogicIO.allStatements.addUnique(FlushOrderStatement::new);
    }
}
