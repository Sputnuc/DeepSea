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
    public String message = defaultMessage();
    public boolean globalAnnouncement;
    public boolean useBuffer;
    public boolean replaceOrder;
    public float charactersPerSecond = 28f;
    public float holdSeconds = 2f;
    public float fadeInSeconds = 0.20f;
    public float fadeOutSeconds = 0.40f;
    public float intervalSeconds;

    public int senderTeamId = -1;
    public float orderFadeInSeconds = 0.22f;
    public float orderFadeOutSeconds = 0.22f;
    public float orderScale = 0.96f;

    private static String defaultMessage(){
        return Core.bundle.get("logic.sendorder.default-message", "Attention: ");
    }

    public SendOrderStatement(){
    }

    public SendOrderStatement(String[] tokens){
        if(tokens.length > 1 && tokens[1].equals("announce")){
            globalAnnouncement = true;
            parseOptions(tokens, 2);
        }else if(tokens.length > 1 && tokens[1].equals("order")){
            if(tokens.length > 2) parseTarget(tokens[2]);
            parseOptions(tokens, 3);
        }else{
            if(tokens.length > 1) parseTarget(tokens[1]);
            parseOptions(tokens, 2);
        }
    }

    private void parseTarget(String token){
        try{
            Team team = Team.get(Integer.parseInt(token));
            if(team != null) targetTeamId = team.id;
        }catch(RuntimeException ignored){
            targetTeamId = Team.sharded.id;
        }
    }

    private void parseOptions(String[] tokens, int index){
        int messageIndex = index;
        for(int i = index; i < tokens.length; i++){
            String token = tokens[i];
            if(token.equals("replace")) replaceOrder = true;
            else if(token.equals("buffer")) useBuffer = true;
            else if(token.startsWith("cps=")) charactersPerSecond = parseFloat(token.substring(4), charactersPerSecond);
            else if(token.startsWith("hold=")) holdSeconds = parseFloat(token.substring(5), holdSeconds);
            else if(token.startsWith("fadein=")) fadeInSeconds = parseFloat(token.substring(7), fadeInSeconds);
            else if(token.startsWith("fadeout=")) fadeOutSeconds = parseFloat(token.substring(8), fadeOutSeconds);
            else if(token.startsWith("interval=")) intervalSeconds = parseFloat(token.substring(9), intervalSeconds);
            else if(token.startsWith("sender=")){
                try{ senderTeamId = Integer.parseInt(token.substring(7)); }catch(RuntimeException ignored){ senderTeamId = -1; }
            }else if(token.startsWith("ofade=")) orderFadeInSeconds = parseFloat(token.substring(6), orderFadeInSeconds);
            else if(token.startsWith("xfade=")) orderFadeOutSeconds = parseFloat(token.substring(6), orderFadeOutSeconds);
            else if(token.startsWith("scale=")) orderScale = parseFloat(token.substring(6), orderScale);
            else if(token.equals("text") && i + 1 < tokens.length){
                messageIndex = i + 1;
                break;
            }else{
                messageIndex = i;
                break;
            }
        }
        if(!useBuffer) parseEncodedMessage(tokens, messageIndex);
    }

    private void parseEncodedMessage(String[] tokens, int index){
        if(tokens.length <= index) return;
        String token = tokens[index];
        if(token.startsWith(encodedPrefix)){
            try{
                message = new String(Base64.getUrlDecoder().decode(token.substring(encodedPrefix.length())), StandardCharsets.UTF_8);
            }catch(IllegalArgumentException ignored){
                message = String.join(" ", java.util.Arrays.copyOfRange(tokens, index, tokens.length));
            }
        }else{
            message = String.join(" ", java.util.Arrays.copyOfRange(tokens, index, tokens.length));
        }
    }

    private void parseLegacyMessage(String[] tokens, int index){
        if(tokens.length <= index) return;
        parseEncodedMessage(tokens, index);
    }

    @Override
    public void build(Table table){
        table.defaults().pad(3f);

        table.add(newLabel(Core.bundle.get("logic.sendorder.delivery", "Delivery"))).left();
        table.button(deliveryText(), Styles.logict, () -> {
            globalAnnouncement = !globalAnnouncement;
            rebuild(table);
        }).size(190f, 40f).get().getLabel().setFontScale(0.86f);

        table.add(newLabel(Core.bundle.get("logic.sendorder.source", "Text source"))).left().padLeft(12f);
        table.button(sourceText(), Styles.logict, () -> {
            useBuffer = !useBuffer;
            rebuild(table);
        }).size(190f, 40f).get().getLabel().setFontScale(0.86f);
        table.row();

        if(!globalAnnouncement){
            table.add(newLabel(Core.bundle.get("logic.sendorder.mode", "Mode"))).left();
            table.button(replaceOrder
                ? Core.bundle.get("logic.sendorder.replace", "Replace order")
                : Core.bundle.get("logic.sendorder.append", "Add order"), Styles.logict, () -> {
                    replaceOrder = !replaceOrder;
                    rebuild(table);
                }).size(190f, 40f).get().getLabel().setFontScale(0.86f);
            buildTargetSelector(table);
            table.row();
            buildOrderSettings(table);
        }else{
            buildGlobalSettings(table);
        }

        if(!useBuffer){
            table.add(newLabel(Core.bundle.get("logic.deepsea.send-order.message", "Message"))).left();
            field(table, message, value -> message = value).width(390f).height(40f).get();
        }
    }

    private Label newLabel(String text){
        Label label = new Label(text, Styles.outlineLabel);
        label.setFontScale(0.82f);
        label.setAlignment(arc.util.Align.left);
        return label;
    }

    private void buildTargetSelector(Table table){
        Team selected = Team.get(targetTeamId);
        if(selected == null){
            selected = Team.sharded;
            targetTeamId = selected.id;
        }
        table.add(newLabel(Core.bundle.get("logic.deepsea.send-order.target", "Team"))).left();
        ButtonGroup<Button> primaryGroup = new ButtonGroup<>();
        TextButton[] other = new TextButton[1];

        for(Team team : primaryTeams){
            char glyph = teamGlyph(team);
            String iconGlyph = String.valueOf(glyph);
            table.button(button -> {
                Label icon = new Label(iconGlyph, Styles.outlineLabel);
                icon.setFontScale(1.05f);
                icon.setColor(team.color);
                icon.setAlignment(arc.util.Align.center);
                button.add(icon).center();
            }, Styles.clearTogglet, () -> {
                targetTeamId = team.id;
                if(other[0] != null) other[0].setText(Core.bundle.get("logic.deepsea.send-order.other", "Other"));
            }).size(42f, 40f).checked(targetTeamId == team.id).group(primaryGroup).get();
        }

        String otherText = isPrimaryTeam(targetTeamId)
            ? Core.bundle.get("logic.deepsea.send-order.other", "Other")
            : selected.localized();
        other[0] = table.button(otherText, Styles.logict, () -> showSelectTable(other[0], (popup, hide) -> {
            popup.background(Styles.black6);
            popup.margin(6f);
            popup.pane(content -> {
                content.defaults().growX().height(44f).pad(2f);
                for(Team team : Team.all){
                    if(team == null || isPrimaryTeam(team.id)) continue;
                    TextButton b = content.button(team.localized(), Styles.flatt, () -> {
                        targetTeamId = team.id;
                        other[0].setText(team.localized());
                        primaryGroup.uncheckAll();
                        hide.run();
                    }).color(team.color).get();
                    b.getLabel().setFontScale(0.9f);
                    content.row();
                }
            }).width(260f).maxHeight(360f);
        })).size(110f, 40f).get();
        other[0].getLabel().setFontScale(0.86f);
        other[0].update(() -> {
            if(isPrimaryTeam(targetTeamId)) other[0].setText(Core.bundle.get("logic.deepsea.send-order.other", "Other"));
        });
    }

    private void buildGlobalSettings(Table table){
        table.row();
        table.add(newLabel(Core.bundle.get("logic.sendorder.cps", "Typing speed"))).left();
        field(table, format(charactersPerSecond), value -> charactersPerSecond = clampFloat(value, 0f, 240f, 28f)).width(90f).height(40f).get();
        table.add(newLabel(Core.bundle.get("logic.sendorder.hold", "Before hide"))).left().padLeft(12f);
        field(table, format(holdSeconds), value -> holdSeconds = clampFloat(value, 0f, 600f, 2f)).width(90f).height(40f).get();

        table.row();
        table.add(newLabel(Core.bundle.get("logic.sendorder.fade-in", "Fade in"))).left();
        field(table, format(fadeInSeconds), value -> fadeInSeconds = clampFloat(value, 0f, 30f, 0.20f)).width(90f).height(40f).get();
        table.add(newLabel(Core.bundle.get("logic.sendorder.interval", "Interval"))).left().padLeft(12f);
        field(table, format(intervalSeconds), value -> intervalSeconds = clampFloat(value, 0f, 600f, 0f)).width(90f).height(40f).get();
        table.add(newLabel(Core.bundle.get("logic.sendorder.fade-out", "Fade out"))).left().padLeft(12f);
        field(table, format(fadeOutSeconds), value -> fadeOutSeconds = clampFloat(value, 0f, 30f, 0.40f)).width(90f).height(40f).get();
    }

    private void buildOrderSettings(Table table){
        table.add(newLabel(Core.bundle.get("logic.sendorder.sender", "Sender"))).left();
        Team senderTeam = senderTeamId < 0 ? null : Team.get(senderTeamId);
        if(senderTeamId >= 0 && senderTeam == null) senderTeamId = -1;
        String senderText = senderTeam == null
            ? Core.bundle.get("logic.sendorder.processor", "Processor team")
            : senderTeam.localized();
        TextButton[] senderButton = new TextButton[1];
        senderButton[0] = table.button(senderText, Styles.logict, () -> showSelectTable(senderButton[0], (popup, hide) -> {
            popup.background(Styles.black6);
            popup.margin(6f);
            popup.pane(content -> {
                content.defaults().growX().height(44f).pad(2f);
                TextButton processor = content.button(Core.bundle.get("logic.sendorder.processor", "Processor team"), Styles.flatt, () -> {
                    senderTeamId = -1;
                    senderButton[0].setText(Core.bundle.get("logic.sendorder.processor", "Processor team"));
                    hide.run();
                }).get();
                processor.getLabel().setFontScale(0.88f);
                content.row();
                for(Team team : Team.all){
                    if(team == null) continue;
                    TextButton b = content.button(team.localized(), Styles.flatt, () -> {
                        senderTeamId = team.id;
                        senderButton[0].setText(team.localized());
                        hide.run();
                    }).color(team.color).get();
                    b.getLabel().setFontScale(0.88f);
                    content.row();
                }
            }).width(260f).maxHeight(360f);
        })).size(190f, 40f).get();
        senderButton[0].getLabel().setFontScale(0.86f);

        table.row();
        table.add(newLabel(Core.bundle.get("logic.sendorder.ofade", "Order fade in"))).left();
        field(table, format(orderFadeInSeconds), value -> orderFadeInSeconds = clampFloat(value, 0f, 30f, 0.22f)).width(90f).height(40f).get();
        table.add(newLabel(Core.bundle.get("logic.sendorder.xfade", "Order fade out"))).left().padLeft(12f);
        field(table, format(orderFadeOutSeconds), value -> orderFadeOutSeconds = clampFloat(value, 0f, 30f, 0.22f)).width(90f).height(40f).get();
        table.add(newLabel(Core.bundle.get("logic.sendorder.scale", "Order scale"))).left().padLeft(12f);
        field(table, format(orderScale), value -> orderScale = clampFloat(value, 0.1f, 2f, 0.96f)).width(90f).height(40f).get();
    }

    private static String format(float value){
        return value == (int)value ? Integer.toString((int)value) : Float.toString(value);
    }

    private static float clampFloat(String value, float min, float max, float fallback){
        try{
            float parsed = Float.parseFloat(value);
            if(!Float.isNaN(parsed) && !Float.isInfinite(parsed)) return Math.max(min, Math.min(max, parsed));
        }catch(RuntimeException ignored){ }
        return fallback;
    }

    private String deliveryText(){
        return globalAnnouncement
            ? Core.bundle.get("logic.sendorder.global", "Global announcement")
            : Core.bundle.get("logic.sendorder.order", "Team order");
    }

    private String sourceText(){
        return useBuffer
            ? Core.bundle.get("logic.sendorder.buffer", "Processor text buffer")
            : Core.bundle.get("logic.sendorder.manual", "Manual text");
    }

    private void rebuild(Table table){
        table.clearChildren();
        build(table);
    }

    @Override
    public LExecutor.LInstruction build(LAssembler assembler){
        return new SendOrderInstruction(targetTeamId, message, globalAnnouncement, useBuffer, replaceOrder,
            charactersPerSecond, holdSeconds, fadeInSeconds, fadeOutSeconds, intervalSeconds,
            senderTeamId, orderFadeInSeconds, orderFadeOutSeconds, orderScale);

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
        builder.append("sendorder ");
        if(globalAnnouncement){
            builder.append("announce ");
            builder.append("cps=").append(format(charactersPerSecond)).append(' ');
            builder.append("hold=").append(format(holdSeconds)).append(' ');
            builder.append("fadein=").append(format(fadeInSeconds)).append(' ');
            builder.append("interval=").append(format(intervalSeconds)).append(' ');
            builder.append("fadeout=").append(format(fadeOutSeconds)).append(' ');
        }else{
            builder.append("order ").append(targetTeamId).append(' ');
            if(replaceOrder) builder.append("replace ");
            if(senderTeamId >= 0) builder.append("sender=").append(senderTeamId).append(' ');
            builder.append("ofade=").append(format(orderFadeInSeconds)).append(' ');
            builder.append("xfade=").append(format(orderFadeOutSeconds)).append(' ');
            builder.append("scale=").append(format(orderScale)).append(' ');

        }
        if(useBuffer){
            builder.append("buffer");
        }else{
            String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(message.getBytes(StandardCharsets.UTF_8));
            builder.append("text ").append(encodedPrefix).append(encoded);
        }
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

    private static float parseFloat(String value, float fallback){
        try{ return Float.parseFloat(value); }catch(RuntimeException ignored){ return fallback; }
    }
}
