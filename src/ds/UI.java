package ds;

import arc.Core;
import arc.graphics.g2d.Font;
import arc.graphics.g2d.GlyphLayout;
import arc.scene.Element;
import arc.scene.Group;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Collapser;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.Align;
import arc.util.Time;
import arc.util.pooling.Pools;
import ds.world.wproc.OrderManager;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.gen.Icon;
import mindustry.ui.Fonts;
import mindustry.ui.Styles;

import static mindustry.Vars.ui;
import arc.scene.actions.Actions;

import java.util.HashSet;
import java.util.Set;

public class UI {
    static Table list;
    static Table ordersList;
    static boolean ordersOpen = Core.settings.getBool("deepsea.orders-open", true);
    static final Set<Long> knownOrderIds = new HashSet<>();
    static int displayedOrderCount = -1;
    static int displayedTeamId = -1;
    static long displayedOrdersRevision = -1L;
    static final float maxWidth = 300f, fade = 0.4f;

    public static void init(){
        knownOrderIds.clear();
        for(OrderManager.Order order : OrderManager.received){
            knownOrderIds.add(order.id);
        }

        Table root = new Table();
        root.setFillParent(true);
        root.touchable = Touchable.disabled;
        root.visible(() -> ui.hudfrag.shown && Vars.state.isGame());
        root.left().marginLeft(8f);

        list = new Table();
        list.left();
        root.add(list).left();
        ui.hudGroup.addChild(root);

        Table ordersRoot = new Table();
        ordersRoot.left();
        ordersRoot.touchable = Touchable.childrenOnly;

        ordersList = new Table();
        ordersList.top().left();
        Table panel = new Table(Styles.black6);
        panel.margin(8f);
        Table orderBody = new Table();
        orderBody.add(ordersList).width(300f).top().left();
        Collapser collapser = new Collapser(orderBody, !ordersOpen);
        collapser.setDuration(0.15f);
        Table heading = new Table();
        heading.left();
        Label teamIcon = new Label("", Styles.outlineLabel);
        teamIcon.setAlignment(Align.center);
        teamIcon.update(() -> {
            Team team = Vars.player == null ? null : Vars.player.team();
            String icon = teamIcon(team);
            teamIcon.setText(icon.isEmpty() ? "[accent]" + Core.bundle.get("ui.orders.icon-fallback", "●") : icon);
            if(team != null) teamIcon.setColor(team.color);
        });
        heading.add(teamIcon).size(24f).padRight(6f);
        heading.add(Core.bundle.get("ui.orders.title", "Orders")).left().expandX();
        heading.button(Icon.downOpen, Styles.emptyi, () -> {
            collapser.toggle(false);
            ordersOpen = !collapser.isCollapsed();
            Core.settings.put("deepsea.orders-open", ordersOpen);
        }).size(20f).update(button -> button.getStyle().imageUp = collapser.isCollapsed() ? Icon.downOpen : Icon.upOpen);

        panel.add(heading).growX().left().row();
        panel.add(collapser).left().row();
        ordersRoot.add(panel).left().row();
        ordersRoot.update(UI::refreshOrdersIfNeeded);

        Element overlayElement = ui.hudGroup.find("overlaymarker");
        Table overlay = overlayElement instanceof Table table ? table : null;
        Element waveSlot = overlay == null ? null : overlay.find("waves/editor");
        Element wavesElement = waveSlot instanceof Group group ? group.find("waves") : null;
        if(wavesElement instanceof Table waves){
            // New Horizon adds its objective list as a row directly after this same table.
            waves.row();
            waves.add(ordersRoot).left().width(329f).row();
        }else{
            Table fallback = new Table();
            fallback.setFillParent(true);
            fallback.top().left().marginTop(180f).marginLeft(8f);
            fallback.touchable = Touchable.childrenOnly;
            fallback.visible(() -> ui.hudfrag.shown && Vars.state.isGame());
            fallback.add(ordersRoot).left();
            ui.hudGroup.addChild(fallback);
        }
    }

    private static String teamIcon(Team team){
        if(team == null) return "";
        String icon = Fonts.getUnicodeStr("team-" + team.name);
        if(icon != null && !icon.isEmpty()) return icon;
        return team.emoji == null ? "" : team.emoji;
    }

    private static void refreshOrdersIfNeeded(){
        int count = OrderManager.received.size;
        int teamId = Vars.player == null || Vars.player.team() == null ? -1 : Vars.player.team().id;
        if(count != displayedOrderCount || teamId != displayedTeamId || displayedOrdersRevision != OrderManager.revision) refreshOrders();
    }

    private static void refreshOrders(){
        if(ordersList == null) return;
        displayedOrderCount = OrderManager.received.size;
        displayedTeamId = Vars.player == null || Vars.player.team() == null ? -1 : Vars.player.team().id;
        displayedOrdersRevision = OrderManager.revision;
        ordersList.clearChildren();

        Seq<OrderManager.Order> orders = new Seq<>();
        for(OrderManager.Order order : OrderManager.received){
            if(order.targetTeamId == displayedTeamId) orders.add(order);
        }
        if(orders.isEmpty()){
            ordersList.add(Core.bundle.get("ui.orders.empty", "No orders for your team.")).left().wrap().width(280f);
            return;
        }

        ordersList.pane(content -> {
            content.top().left();
            for(OrderManager.Order order : orders){
                Table rowContainer = new Table(Styles.black3);
                rowContainer.left().defaults().left();
                rowContainer.add(order.sender.localized()).color(order.sender.color).row();
                Label message = new Label(order.text.replace('_', ' '), Styles.outlineLabel);
                message.setWrap(true);
                message.setAlignment(Align.left);
                rowContainer.add(message).width(280f).left();

                if(knownOrderIds.add(order.id)){
                    rowContainer.setTransform(true);
                    rowContainer.setScale(0.96f);
                    rowContainer.color.a = 0f;
                    rowContainer.actions(Actions.parallel(
                        Actions.fadeIn(0.22f),
                        Actions.scaleTo(1f, 1f, 0.22f)
                    ));
                }

                content.add(rowContainer).width(288f).padBottom(4f).row();
            }
        }).width(300f).maxHeight(360f).top().left();
    }

    public static void message(String full, float cps, float hold){
        if(list == null) return;

        String text = wrap(full, maxWidth);
        int total = text.length();
        boolean instant = cps <= 0f;

        Table msg = new Table(Styles.black6);
        msg.margin(8f);
        Label label = new Label("", Styles.outlineLabel);
        label.setWrap(false); // width follows currently visible text
        label.setAlignment(Align.left);
        msg.add(label).left();

        float[] t = {0f};
        int[] last = {-1};
        msg.update(() -> {
            t[0] += Time.delta / 60f;
            int n = instant ? total : Math.min(total, (int)(t[0] * cps));
            if(n == last[0]) return;
            last[0] = n;

            // don't cut inside a [color] tag
            int open = text.lastIndexOf('[', Math.max(0, n - 1));
            if(open >= 0 && n > 0){
                int close = text.indexOf(']', open);
                if(close >= n) n = Math.min(total, close + 1);
            }
            label.setText(text.substring(0, n));
        });

        float typeTime = instant ? 0f : total / cps;
        msg.color.a = 0f;
        msg.actions(
                Actions.fadeIn(0.2f),
                Actions.delay(typeTime + hold),
                Actions.fadeOut(fade),
                Actions.run(() -> list.removeChild(msg))
        );

        list.add(msg).left().padBottom(4f).row();
    }

    static String wrap(String s, float max){
        Font font = Fonts.outline;
        GlyphLayout gl = Pools.obtain(GlyphLayout.class, GlyphLayout::new);
        StringBuilder out = new StringBuilder();
        String[] paragraphs = s.split("\n", -1);

        for(int p = 0; p < paragraphs.length; p++){
            if(p > 0) out.append('\n');
            String[] words = paragraphs[p].split(" ", -1);
            StringBuilder line = new StringBuilder();
            for(int i = 0; i < words.length; i++){
                if(i == 0){
                    line.append(words[i]);
                    continue;
                }
                gl.setText(font, line + " " + words[i]);
                if(gl.width > max){
                    out.append(line).append('\n');
                    line.setLength(0);
                    line.append(words[i]);
                }else{
                    line.append(' ').append(words[i]);
                }
            }
            out.append(line);
        }
        Pools.free(gl);
        return out.toString();
    }
}
