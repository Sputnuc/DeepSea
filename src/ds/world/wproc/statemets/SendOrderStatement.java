package ds.world.wproc.statemets;

import arc.Core;
import arc.scene.ui.Button;
import arc.scene.ui.ButtonGroup;
import arc.scene.ui.Label;
import arc.scene.ui.TextButton;
import arc.scene.ui.layout.Table;
import ds.world.wproc.instructions.SendOrderInstruction;
import mindustry.game.Team;
import mindustry.gen.Iconc;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.logic.LStatement;
import mindustry.ui.Styles;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class SendOrderStatement extends LStatement {
    private static final String encodedPrefix = "b64_";
    private static final Team[] primaryTeams = {Team.sharded, Team.crux, Team.derelict, Team.malis};

    public int targetTeamId = Team.sharded.id;
    public String message = "";

    public SendOrderStatement(){
    }

    public SendOrderStatement(String[] tokens){
        if(tokens.length > 1){
            try{
                Team team = Team.get(Integer.parseInt(tokens[1]));
                if(team != null) targetTeamId = team.id;
            }catch(RuntimeException ignored){
                targetTeamId = Team.sharded.id;
            }
        }
        if(tokens.length > 2){
            String token = tokens[2];
            if(token.startsWith(encodedPrefix)){
                try{
                    message = new String(Base64.getUrlDecoder().decode(token.substring(encodedPrefix.length())), StandardCharsets.UTF_8);
                }catch(IllegalArgumentException ignored){
                    message = String.join(" ", java.util.Arrays.copyOfRange(tokens, 2, tokens.length));
                }
            }else{
                // Accept both quoted legacy strings and unquoted text containing spaces.
                message = String.join(" ", java.util.Arrays.copyOfRange(tokens, 2, tokens.length));
            }
        }
    }

    @Override
    public void build(Table table){
        Team selected = Team.get(targetTeamId);
        if(selected == null){
            selected = Team.sharded;
            targetTeamId = selected.id;
        }
        table.add(Core.bundle.get("logic.deepsea.send-order.target", "Team")).padRight(4f);
        ButtonGroup<Button> primaryGroup = new ButtonGroup<>();
        TextButton[] other = new TextButton[1];

        for(Team team : primaryTeams){
            char glyph = teamGlyph(team);
            String iconGlyph = String.valueOf(glyph);
            table.button(button -> {
                Label icon = new Label(iconGlyph, Styles.outlineLabel);
                icon.setColor(team.color);
                icon.setAlignment(arc.util.Align.center);
                button.add(icon);
            }, Styles.clearTogglet, () -> {
                targetTeamId = team.id;
                if(other[0] != null) other[0].setText(Core.bundle.get("logic.deepsea.send-order.other", "Other"));
            })
                .size(34f).checked(targetTeamId == team.id).group(primaryGroup).get();
        }

        String otherText = isPrimaryTeam(targetTeamId)
            ? Core.bundle.get("logic.deepsea.send-order.other", "Other")
            : selected.localized();
        other[0] = table.button(otherText, Styles.logict, () -> showSelectTable(other[0], (popup, hide) -> {
            popup.background(Styles.black6);
            popup.pane(content -> {
                content.defaults().growX().height(36f);
                for(Team team : Team.all){
                    if(team == null || isPrimaryTeam(team.id)) continue;
                    content.button(team.localized(), Styles.flatt, () -> {
                        targetTeamId = team.id;
                        other[0].setText(team.localized());
                        primaryGroup.uncheckAll();
                        hide.run();
                    }).color(team.color).row();
                }
            }).width(200f).maxHeight(280f);
        })).size(88f, 34f).get();
        other[0].update(() -> {
            if(isPrimaryTeam(targetTeamId)) other[0].setText(Core.bundle.get("logic.deepsea.send-order.other", "Other"));
        });
        table.add(Core.bundle.get("logic.deepsea.send-order.message", "Message")).padLeft(8f).padRight(4f);
        field(table, message, value -> message = value).width(220f).get();
    }

    @Override
    public LExecutor.LInstruction build(LAssembler assembler){
        return new SendOrderInstruction(targetTeamId, message);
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
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(message.getBytes(StandardCharsets.UTF_8));
        builder.append("sendorder ").append(targetTeamId).append(' ').append(encodedPrefix).append(encoded);
    }

    private static boolean isPrimaryTeam(int teamId){
        for(Team team : primaryTeams){
            if(team.id == teamId) return true;
        }
        return false;
    }

    private static char teamGlyph(Team team){
        if(team == Team.sharded) return Iconc.teamSharded;
        if(team == Team.crux) return Iconc.teamCrux;
        if(team == Team.derelict) return Iconc.teamDerelict;
        if(team == Team.malis) return Iconc.teamMalis;
        return Iconc.teamSharded;
    }
}
