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
import arc.scene.ui.Label;

public class ResetOrdersStatement extends LStatement {
    public int targetTeamId = -1;
    public int resetMode;
    public int keepCount = 1;

    public ResetOrdersStatement(){
    }

    public ResetOrdersStatement(String[] tokens){
        if(tokens.length <= 1) return;
        if(tokens[1].equals("all")) resetMode = 0;
        else if(tokens[1].equals("sender") && tokens.length > 2){
            resetMode = 2;
            parseTeam(tokens[2]);
        }else if(tokens[1].equals("keep") && tokens.length > 3){
            resetMode = 3;
            parseTeam(tokens[2]);
            try{ keepCount = Integer.parseInt(tokens[3]); }catch(RuntimeException ignored){ keepCount = 1; }
        }else{
            resetMode = 1;
            parseTeam(tokens[1]);
        }
    }

    private void parseTeam(String token){
        try{ targetTeamId = Integer.parseInt(token); }catch(RuntimeException ignored){ targetTeamId = -1; }
    }

    @Override
    public void build(Table table){
        table.defaults().pad(3f);
        table.add(resetLabel(Core.bundle.get("logic.resetorders.target", "Reset"))).left();
        TextButton[] button = new TextButton[1];

        button[0] = table.button(modeText(), Styles.logict, () -> showSelectTable(button[0], (popup, hide) -> {
            popup.background(Styles.black6);
            popup.margin(8f);
            popup.pane(content -> {
                content.defaults().growX().height(44f).pad(3f);

                TextButton all = content.button(Core.bundle.get("logic.resetorders.all", "All teams"), Styles.flatt, () -> {
                    resetMode = 0;
                    targetTeamId = -1;
                    button[0].setText(modeText());
                    hide.run();
                }).get();
                all.getLabel().setFontScale(0.9f);
                content.row();

                for(Team team : Team.all){
                    if(team == null) continue;

                    content.add(resetLabel(team.localized())).color(team.color).left().padTop(5f).row();

                    TextButton teamReset = content.button(Core.bundle.get("logic.resetorders.team-prefix", "Team:") + " " + team.localized(), Styles.flatt, () -> {
                        resetMode = 1;
                        targetTeamId = team.id;
                        button[0].setText(modeText());
                        hide.run();
                    }).color(team.color).get();
                    teamReset.getLabel().setFontScale(0.86f);
                    content.row();

                    TextButton senderReset = content.button(Core.bundle.get("logic.resetorders.sender-prefix", "Sender:") + " " + team.localized(), Styles.flatt, () -> {
                        resetMode = 2;
                        targetTeamId = team.id;
                        button[0].setText(modeText());
                        hide.run();
                    }).color(team.color).get();
                    senderReset.getLabel().setFontScale(0.86f);
                    content.row();

                    TextButton keepReset = content.button(Core.bundle.get("logic.resetorders.keep-prefix", "Keep latest:") + " " + team.localized(), Styles.flatt, () -> {
                        resetMode = 3;
                        targetTeamId = team.id;
                        button[0].setText(modeText());
                        hide.run();
                    }).color(team.color).get();
                    keepReset.getLabel().setFontScale(0.86f);
                    content.row();
                }
            }).width(330f).maxHeight(420f);
        })).size(260f, 40f).get();
        button[0].getLabel().setFontScale(0.86f);

        if(resetMode == 3){
            table.add(resetLabel(Core.bundle.get("logic.resetorders.keep-count", "Keep count"))).left().padLeft(12f);
            field(table, Integer.toString(keepCount), value -> {
                try{ keepCount = Math.max(0, Integer.parseInt(value)); }catch(RuntimeException ignored){ keepCount = 1; }
            }).width(90f).height(40f).get();
        }
    }

    private Label resetLabel(String text){
        Label label = new Label(text, Styles.outlineLabel);
        label.setFontScale(0.82f);
        label.setAlignment(arc.util.Align.left);
        return label;
    }

    private String modeText(){
        Team team = Team.get(targetTeamId);
        if(resetMode == 0) return Core.bundle.get("logic.resetorders.all", "All teams");
        if(resetMode == 1) return Core.bundle.get("logic.resetorders.team-prefix", "Team:") + " " + (team == null ? targetTeamId : team.localized());
        if(resetMode == 2) return Core.bundle.get("logic.resetorders.sender-prefix", "Sender:") + " " + (team == null ? targetTeamId : team.localized());
        return Core.bundle.get("logic.resetorders.keep-prefix", "Keep latest:") + " " + (team == null ? targetTeamId : team.localized());
    }

    @Override
    public LExecutor.LInstruction build(LAssembler assembler){
        return new ResetOrdersInstruction(resetMode, targetTeamId, keepCount);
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
        builder.append("resetorders ");
        if(resetMode == 0){
            builder.append("all");
        }else if(resetMode == 1){
            builder.append(targetTeamId);
        }else if(resetMode == 2){
            builder.append("sender ").append(targetTeamId);
        }else{
            builder.append("keep ").append(targetTeamId).append(' ').append(keepCount);
        }
    }
}
