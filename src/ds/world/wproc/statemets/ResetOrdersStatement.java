package ds.world.wproc.statemets;

import arc.Core;
import arc.scene.ui.Button;
import arc.scene.ui.TextButton;
import arc.scene.ui.layout.Table;
import mindustry.game.Team;
import mindustry.ui.Styles;
import ds.world.wproc.instructions.ResetOrdersInstruction;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.logic.LStatement;

public class ResetOrdersStatement extends LStatement {
    public int targetTeamId = -1;

    public ResetOrdersStatement(){
    }

    public ResetOrdersStatement(String[] tokens){
        if(tokens.length > 1){
            try{
                targetTeamId = Integer.parseInt(tokens[1]);
            }catch(RuntimeException ignored){
                targetTeamId = -1;
            }
        }
    }

    @Override
    public void build(Table table){
        table.add(Core.bundle.get("logic.resetorders.target", "Reset")).padRight(4f);
        Team selected = Team.get(targetTeamId);
        String selectedText = targetTeamId < 0
            ? Core.bundle.get("logic.resetorders.all", "All teams")
            : (selected == null ? Core.bundle.get("logic.resetorders.all", "All teams") : selected.localized());
        TextButton[] button = new TextButton[1];

        button[0] = table.button(selectedText, Styles.logict, () -> showSelectTable(button[0], (popup, hide) -> {
            popup.background(Styles.black6);
            popup.pane(content -> {
                content.defaults().growX().height(36f);
                content.button(Core.bundle.get("logic.resetorders.all", "All teams"), Styles.flatt, () -> {
                    targetTeamId = -1;
                    button[0].setText(Core.bundle.get("logic.resetorders.all", "All teams"));
                    hide.run();
                }).row();
                for(Team team : Team.all){
                    if(team == null) continue;
                    content.button(team.localized(), Styles.flatt, () -> {
                        targetTeamId = team.id;
                        button[0].setText(team.localized());
                        hide.run();
                    }).color(team.color).row();
                }
            }).width(200f).maxHeight(280f);
        })).size(150f, 34f).get();
    }

    @Override
    public LExecutor.LInstruction build(LAssembler assembler){
        return new ResetOrdersInstruction(targetTeamId);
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
        builder.append("resetorders");
        if(targetTeamId >= 0) builder.append(' ').append(targetTeamId);
    }
}
