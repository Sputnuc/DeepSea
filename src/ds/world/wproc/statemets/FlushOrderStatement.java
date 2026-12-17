package ds.world.wproc.statemets;

import arc.Core;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Table;
import ds.world.wproc.instructions.FlushOrderInstruction;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.logic.LStatement;

public class FlushOrderStatement extends LStatement {
    public float charactersPerSecond = 28f;
    public float holdSeconds = 2f;
    public float fadeInSeconds = 0.20f;
    public float fadeOutSeconds = 0.40f;
    public float intervalSeconds;

    public FlushOrderStatement(){
    }

    public FlushOrderStatement(String[] tokens){
        for(int i = 1; i < tokens.length; i++){
            String token = tokens[i];
            try{
                if(token.startsWith("cps=")) charactersPerSecond = Float.parseFloat(token.substring(4));
                else if(token.startsWith("hold=")) holdSeconds = Float.parseFloat(token.substring(5));
                else if(token.startsWith("fadein=")) fadeInSeconds = Float.parseFloat(token.substring(7));
                else if(token.startsWith("fadeout=")) fadeOutSeconds = Float.parseFloat(token.substring(8));
                else if(token.startsWith("interval=")) intervalSeconds = Float.parseFloat(token.substring(9));
            }catch(RuntimeException ignored){ }
        }
    }

    @Override
    public void build(Table table){
        table.defaults().pad(3f);
        table.add(flushLabel(Core.bundle.get("logic.flushorder.name", "Show cutscene text"))).left();
        table.row();

        table.add(flushLabel(Core.bundle.get("logic.sendorder.cps", "Typing speed"))).left();
        field(table, format(charactersPerSecond), value -> charactersPerSecond = clamp(value, 0f, 240f, 28f)).width(90f).height(40f).get();
        table.add(flushLabel(Core.bundle.get("logic.sendorder.hold", "Before hide"))).left().padLeft(12f);
        field(table, format(holdSeconds), value -> holdSeconds = clamp(value, 0f, 600f, 2f)).width(90f).height(40f).get();

        table.row();
        table.add(flushLabel(Core.bundle.get("logic.sendorder.fade-in", "Fade in"))).left();
        field(table, format(fadeInSeconds), value -> fadeInSeconds = clamp(value, 0f, 30f, 0.20f)).width(90f).height(40f).get();
        table.add(flushLabel(Core.bundle.get("logic.sendorder.interval", "Interval"))).left().padLeft(12f);
        field(table, format(intervalSeconds), value -> intervalSeconds = clamp(value, 0f, 600f, 0f)).width(90f).height(40f).get();
        table.add(flushLabel(Core.bundle.get("logic.sendorder.fade-out", "Fade out"))).left().padLeft(12f);
        field(table, format(fadeOutSeconds), value -> fadeOutSeconds = clamp(value, 0f, 30f, 0.40f)).width(90f).height(40f).get();
    }

    private Label flushLabel(String text){
        Label label = new Label(text, mindustry.ui.Styles.outlineLabel);
        label.setFontScale(0.82f);
        label.setAlignment(arc.util.Align.left);
        return label;
    }

    private static String format(float value){
        return value == (int)value ? Integer.toString((int)value) : Float.toString(value);
    }

    private static float clamp(String value, float min, float max, float fallback){
        try{
            float parsed = Float.parseFloat(value);
            if(!Float.isNaN(parsed) && !Float.isInfinite(parsed)) return Math.max(min, Math.min(max, parsed));
        }catch(RuntimeException ignored){ }
        return fallback;
    }

    @Override
    public LExecutor.LInstruction build(LAssembler assembler){
        return new FlushOrderInstruction(charactersPerSecond, holdSeconds, fadeInSeconds, fadeOutSeconds, intervalSeconds);
    }

    @Override
    public LCategory category(){
        return LCategory.world;
    }

    @Override
    public boolean privileged(){
        return true;
    }

    @Override
    public void write(StringBuilder builder){
        builder.append("flushorder");
        builder.append(" cps=").append(format(charactersPerSecond));
        builder.append(" hold=").append(format(holdSeconds));
        builder.append(" fadein=").append(format(fadeInSeconds));
        builder.append(" interval=").append(format(intervalSeconds));
        builder.append(" fadeout=").append(format(fadeOutSeconds));
    }
}