package ds;

import arc.Core;
import arc.graphics.g2d.Font;
import arc.graphics.g2d.GlyphLayout;
import arc.math.geom.Vec2;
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
import mindustry.gen.Tex;
import mindustry.ui.Fonts;
import mindustry.ui.Styles;

import static mindustry.Vars.ui;
import arc.scene.actions.Actions;

import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class UI {
    static Table list;
    static Table ordersList;
    static boolean ordersOpen = Core.settings.getBool("deepsea.orders-open", true);
    static final Set<Long> knownOrderIds = new HashSet<>();
    static final Set<Long> fadingOrderIds = new HashSet<>();
    static final Map<Long, Table> orderRows = new HashMap<>();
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

        Table ordersOverlay = new Table();
        ordersOverlay.setFillParent(true);
        ordersOverlay.top().left();
        ordersOverlay.touchable = Touchable.childrenOnly;
        ordersOverlay.visible(() -> ui.hudfrag.shown && Vars.state.isGame());

        Table ordersRoot = new Table();
        ordersRoot.left();
        ordersRoot.touchable = Touchable.childrenOnly;

        ordersList = new Table();
        ordersList.top().left();
        Table panel = new Table(Tex.buttonEdge4);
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
        ordersOverlay.addChild(ordersRoot);
        boolean[] integrated = {false};
        ordersOverlay.update(() -> {
            ordersOverlay.setSize(ui.hudGroup.getWidth(), ui.hudGroup.getHeight());
            if(!integrated[0]) integrated[0] = integrateOrders(ordersRoot, ordersOverlay);
            if(!integrated[0]) positionOrders(ordersRoot, ordersOverlay);
        });
        ui.hudGroup.addChild(ordersOverlay);
    }

    private static String teamIcon(Team team){
        if(team == null) return "";
        String icon = Fonts.getUnicodeStr("team-" + team.name);
        if(icon != null && !icon.isEmpty()) return icon;
        return team.emoji == null ? "" : team.emoji;
    }

    private static boolean integrateOrders(Table ordersRoot, Table ordersOverlay){
        Table waves = findWavesTable();
        if(waves == null) return false;

        Table info = findTable(waves, "infotable", "table-infotable");

        if(info == null) return false;
        info.validate();
        float contentWidth = info.getPrefWidth();
        if(contentWidth <= 0f) contentWidth = 329f;

        info.remove();
        waves.row().add(ordersRoot).width(contentWidth).left().padBottom(4f).row();
        waves.add(info).width(contentWidth).left();
        waves.invalidateHierarchy();
        ordersOverlay.remove();
        return true;
    }

    private static void positionOrders(Table ordersRoot, Table fallbackParent){
        if(ui.hudGroup == null) return;

        float width = ordersRoot.getPrefWidth();
        float height = ordersRoot.getPrefHeight();
        ordersRoot.setSize(width, height);
        ordersRoot.validate();
        Table waves = findWavesTable();
        Table status = findTable(waves, "statustable", "table-statustable");
        Table info = findTable(waves, "infotable", "table-infotable");
        if(status == null) status = findTable("statustable", "table-statustable");
        if(info == null) info = findTable("infotable", "table-infotable");
        Group positionParent = waves == null ? fallbackParent : waves;

        if(ordersRoot.parent != positionParent){
            ordersRoot.remove();
            positionParent.addChild(ordersRoot);
        }

        float x;
        float y;
        if(hasBounds(status) && hasBounds(info)){
            Vec2 position = betweenTables(status, info, width, height, positionParent);
            x = position.x;
            y = position.y;
        }else if(waves != null){
            x = 0f;
            y = 0f;
        }else{
            x = 8f;
            y = ui.hudGroup.getHeight() - 180f - height;
        }
        setClampedOrderPosition(ordersRoot, positionParent, x, y, width, height);
    }

    private static boolean hasBounds(Element element){
        return element != null && element.getWidth() > 1f && element.getHeight() > 1f;
    }

    private static void setClampedOrderPosition(Table ordersRoot, Group positionParent, float x, float y, float width, float height){
        Vec2 hudBottomLeft = positionParent.stageToLocalCoordinates(ui.hudGroup.localToStageCoordinates(new Vec2(0f, 0f)));
        Vec2 hudTopRight = positionParent.stageToLocalCoordinates(ui.hudGroup.localToStageCoordinates(new Vec2(ui.hudGroup.getWidth(), ui.hudGroup.getHeight())));
        float minX = Math.min(hudBottomLeft.x, hudTopRight.x);
        float minY = Math.min(hudBottomLeft.y, hudTopRight.y);
        float maxX = Math.max(minX, Math.max(hudBottomLeft.x, hudTopRight.x) - width);
        float maxY = Math.max(minY, Math.max(hudBottomLeft.y, hudTopRight.y) - height);
        if(Float.isNaN(x) || Float.isInfinite(x)) x = 8f;
        if(Float.isNaN(y) || Float.isInfinite(y)) y = maxY;
        x = Math.max(minX, Math.min(x, maxX));
        y = Math.max(minY, Math.min(y, maxY));
        ordersRoot.setPosition(x, y);
    }

    private static Table findTable(Table parent, String... names){
        if(parent != null){
            for(String name : names){
                Element element = parent.find(name);
                if(element instanceof Table table) return table;
            }
        }
        return findTable(names);
    }

    private static Table findTable(String... names){
        for(String name : names){
            Element element = ui.hudGroup.find(name);
            if(!(element instanceof Table) && Core.scene != null && Core.scene.root != null){
                element = Core.scene.root.find(name);
            }
            if(element instanceof Table table) return table;
        }
        return null;
    }

    private static Vec2 betweenTables(Table first, Table second, float width, float height, Group positionParent){
        Vec2 firstBottomLeft = localPoint(first, 0f, 0f, positionParent);
        Vec2 firstTopRight = localPoint(first, first.getWidth(), first.getHeight(), positionParent);
        Vec2 secondBottomLeft = localPoint(second, 0f, 0f, positionParent);
        Vec2 secondTopRight = localPoint(second, second.getWidth(), second.getHeight(), positionParent);

        float centerX = (firstBottomLeft.x + firstTopRight.x + secondBottomLeft.x + secondTopRight.x) / 4f;
        float centerY = (firstBottomLeft.y + firstTopRight.y + secondBottomLeft.y + secondTopRight.y) / 4f;
        float x = centerX - width / 2f;
        float y = centerY - height / 2f;
        boolean overlapsX = firstBottomLeft.x < secondTopRight.x && secondBottomLeft.x < firstTopRight.x;

        if(overlapsX && firstBottomLeft.y >= secondTopRight.y){
            y = secondTopRight.y + Math.max(0f, firstBottomLeft.y - secondTopRight.y - height) / 2f;
        }else if(overlapsX && secondBottomLeft.y >= firstTopRight.y){
            y = firstTopRight.y + Math.max(0f, secondBottomLeft.y - firstTopRight.y - height) / 2f;
        }else if(firstTopRight.x <= secondBottomLeft.x){
            x = firstTopRight.x + Math.max(0f, secondBottomLeft.x - firstTopRight.x - width) / 2f;
        }else if(secondTopRight.x <= firstBottomLeft.x){
            x = secondTopRight.x + Math.max(0f, firstBottomLeft.x - secondTopRight.x - width) / 2f;
        }
        return new Vec2(x, y);
    }

    private static Table findWavesTable(){
        Element marker = ui.hudGroup.find("overlaymarker");
        Element waveSlot = marker instanceof Group group ? group.find("waves/editor") : null;
        Element waves = waveSlot instanceof Group group ? group.find("waves") : null;
        return waves instanceof Table table ? table : null;
    }

    private static Vec2 localPoint(Element element, float x, float y, Group parent){
        Vec2 point = element.localToStageCoordinates(new Vec2(x, y));
        return parent.stageToLocalCoordinates(point);
    }

    private static void refreshOrdersIfNeeded(){
        int teamId = Vars.player == null || Vars.player.team() == null ? -1 : Vars.player.team().id;
        if(teamId == displayedTeamId){
            for(long orderId : fadingOrderIds){
                if(orderRows.containsKey(orderId)) return;
            }
        }
        int count = OrderManager.received.size;
        if(count != displayedOrderCount || teamId != displayedTeamId || displayedOrdersRevision != OrderManager.revision) refreshOrders();
    }

    private static void refreshOrders(){
        if(ordersList == null) return;
        displayedOrderCount = OrderManager.received.size;
        displayedTeamId = Vars.player == null || Vars.player.team() == null ? -1 : Vars.player.team().id;
        displayedOrdersRevision = OrderManager.revision;
        ordersList.clearChildren();
        orderRows.clear();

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
                orderRows.put(order.id, rowContainer);
                rowContainer.left().defaults().left();
                rowContainer.add(order.sender.localized()).color(order.sender.color).row();
                Label message = new Label(order.text.replace('_', ' '), Styles.outlineLabel);
                message.setWrap(true);
                message.setAlignment(Align.left);
                rowContainer.add(message).width(280f).left();

                if(knownOrderIds.add(order.id)){
                    rowContainer.setTransform(true);
                    rowContainer.setScale(order.scale);
                    rowContainer.color.a = 0f;
                    rowContainer.actions(Actions.parallel(
                        Actions.fadeIn(order.fadeInSeconds),
                        Actions.scaleTo(1f, 1f, order.fadeInSeconds)
                    ));
                }

                content.add(rowContainer).width(288f).padBottom(4f).row();
            }
        }).width(300f).maxHeight(360f).top().left();
    }

    public static void fadeOutOrders(Set<Long> orderIds){
        if(orderIds == null || orderIds.isEmpty()) return;
        fadingOrderIds.addAll(orderIds);
        for(OrderManager.Order order : OrderManager.received){
            if(orderIds.contains(order.id)) animateOrderRow(order, order.fadeOutSeconds);
        }
    }

    public static void completeOrderFade(Set<Long> orderIds){
        if(orderIds != null) fadingOrderIds.removeAll(orderIds);
    }

    public static void fadeOutTeamOrders(int teamId, float duration){
        if(Vars.player == null || Vars.player.team() == null || Vars.player.team().id != teamId) return;
        for(OrderManager.Order order : OrderManager.received){
            if(order.targetTeamId == teamId) animateOrderRow(order, duration);
        }
    }

    private static void animateOrderRow(OrderManager.Order order, float duration){
        Table row = orderRows.get(order.id);
        if(row == null) return;
        row.setTransform(true);
        float safeDuration = Math.max(0.05f, duration);
        float targetScale = Math.min(order.scale, 0.96f);
        row.actions(Actions.parallel(
            Actions.fadeOut(safeDuration),
            Actions.scaleTo(targetScale, targetScale, safeDuration)
        ));
    }

    public static void message(String full, float cps, float hold){
        message(full, cps, hold, 0.20f, 0.40f, 0f);
    }

    public static void message(String full, float cps, float hold, float fadeIn, float fadeOut, float interval){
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
                Actions.fadeIn(fadeIn),
                Actions.delay(typeTime + hold + interval),
                Actions.fadeOut(fadeOut),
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
