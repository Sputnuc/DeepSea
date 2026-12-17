package ds.world.wproc;

import arc.Events;
import arc.struct.Seq;
import arc.struct.StringMap;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.gen.Call;
import mindustry.gen.Groups;
import mindustry.gen.Player;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import ds.content.DSSounds;
import mindustry.gen.Sounds;

public final class OrderManager {
    private static final String packet = "deepsea-order";

    private static final String storageKey = "deepsea-orders";
    private static final int maxOrders = 100;
    private static final int maxMessageLength = 256;

    public static final Seq<Order> received = new Seq<>();
    private static final Seq<Order> sent = new Seq<>();
    private static final Map<Long, Float> replacementFades = new HashMap<>();
    private static final Set<Long> removingOrderIds = new HashSet<>();
    private static long nextId;
    public static long revision;
    private static boolean initialized;
    private static boolean clientInitialized;
    private static boolean serverInitialized;

    private OrderManager(){
    }

    public static void init(){
        if(initialized) return;
        initialized = true;

        Events.on(EventType.WorldLoadEvent.class, event -> loadOrders());
        Events.on(EventType.PlayerJoin.class, event -> sendHistory(event.player));
        Events.on(EventType.ServerLoadEvent.class, event -> initServer());
        initServer();
    }

    private static void initServer(){
        if(serverInitialized || Vars.netServer == null) return;
        serverInitialized = true;
    }

    public static void initClient(){
        if(clientInitialized || Vars.headless || Vars.netClient == null) return;
        clientInitialized = true;
        Vars.netClient.addPacketHandler(packet, OrderManager::receive);
        Vars.netClient.addPacketHandler("deepsea-order-clear-team", payload -> {
            if(payload == null || Vars.headless) return;
            if(payload.startsWith("replace|")){
                String[] parts = payload.split("\\|");
                try{
                    int teamId = Integer.parseInt(parts[1]);
                    long keepId = parts.length > 2 ? Long.parseLong(parts[2]) : -1L;
                    float fadeOut = parts.length > 3 ? parseFloat(parts[3], 0.22f) : 0.22f;
                    fadeOut = clamp(fadeOut, 0f, 30f, 0.22f);
                    replacementFades.put(keepId, fadeOut);
                    ds.UI.fadeOutTeamOrders(teamId, fadeOut);
                }catch(RuntimeException ignored){ }
            }else if(payload.equals("all")){
                clearReceivedAll();
            }else{
                try{
                    clearReceived(Integer.parseInt(payload));
                }catch(NumberFormatException ignored){
                    return;
                }
            }
            Sounds.uiChat.play();
        });
        Vars.netClient.addPacketHandler("deepsea-order-reset-sender", payload -> {
            if(payload == null || Vars.headless) return;
            try{
                int senderId = Integer.parseInt(payload);
                clearReceivedFromSender(senderId);
                Sounds.uiChat.play();
            }catch(RuntimeException ignored){ }
        });
        Vars.netClient.addPacketHandler("deepsea-order-reset-count", payload -> {
            if(payload == null || Vars.headless) return;
            try{
                String[] parts = payload.split("\\|");
                int teamId = Integer.parseInt(parts[0]);
                int keepCount = Integer.parseInt(parts[1]);
                clearReceivedKeepingLatest(teamId, keepCount);
                Sounds.uiChat.play();
            }catch(RuntimeException ignored){ }
        });
    }

    public static boolean hasOrdersFor(int teamId){
        for(Order order : received){
            if(order.targetTeamId == teamId) return true;
        }
        return false;
    }

    private static void clearReceived(int teamId){
        Set<Long> orderIds = new HashSet<>();
        for(Order order : received){
            if(order.targetTeamId == teamId) orderIds.add(order.id);
        }
        removeReceivedAnimated(orderIds);
    }

    private static void clearReceivedAll(){
        Set<Long> orderIds = new HashSet<>();
        for(Order order : received) orderIds.add(order.id);
        removeReceivedAnimated(orderIds);
    }

    private static void clearReceivedFromSender(int senderId){
        Set<Long> orderIds = new HashSet<>();
        for(Order order : received){
            if(order.sender.id == senderId) orderIds.add(order.id);
        }
        removeReceivedAnimated(orderIds);
    }

    private static void clearReceivedKeepingLatest(int teamId, int keepCount){
        Set<Long> orderIds = new HashSet<>();
        int count = 0;
        for(int i = received.size - 1; i >= 0; i--){
            Order order = received.get(i);
            if(order.targetTeamId == teamId && ++count > keepCount) orderIds.add(order.id);
        }
        removeReceivedAnimated(orderIds);
    }

    private static void removeReceivedAnimated(Set<Long> orderIds){
        orderIds.removeAll(removingOrderIds);
        if(orderIds.isEmpty()) return;
        if(Vars.headless){
            removeReceivedIds(orderIds);
            revision++;
            return;
        }

        removingOrderIds.addAll(orderIds);
        float duration = 0.05f;
        for(Order order : received){
            if(orderIds.contains(order.id)) duration = Math.max(duration, order.fadeOutSeconds);
        }
        ds.UI.fadeOutOrders(orderIds);
        float delay = duration;
        arc.util.Time.run(delay * 60f, () -> {
            removeReceivedIds(orderIds);
            removingOrderIds.removeAll(orderIds);
            ds.UI.completeOrderFade(orderIds);
            revision++;
        });
    }

    private static void removeReceivedIds(Set<Long> orderIds){
        for(int i = received.size - 1; i >= 0; i--){
            if(orderIds.contains(received.get(i).id)) received.remove(i);
        }
    }

    private static void clearReceivedExcept(int teamId, long keepId){
        for(int i = received.size - 1; i >= 0; i--){
            Order order = received.get(i);
            if(order.targetTeamId == teamId && order.id != keepId) received.remove(i);
        }
        revision++;
    }

    public static void send(Team sender, int targetTeamId, String text){
        send(sender, targetTeamId, text, 0.22f, 0.22f, 0.96f);
    }

    public static void send(Team sender, int targetTeamId, String text,
                            float fadeIn, float fadeOut, float scale){
        if(sender == null || text == null) return;
        String message = text.trim();
        if(message.isEmpty()) return;
        if(message.length() > maxMessageLength) message = message.substring(0, maxMessageLength);

        Team target = Team.get(targetTeamId);
        if(target == null) return;

        Order order = new Order(++nextId, sender, target.id, message,
            clamp(fadeIn, 0f, 30f, 0.22f),
            clamp(fadeOut, 0f, 30f, 0.22f),
            clamp(scale, 0.1f, 2f, 0.96f));
        sent.add(order);
        while(sent.size > maxOrders) sent.remove(0);
        persistOrders();

        String payload = encode(order);
        if(Vars.net != null && Vars.net.server() && Groups.player != null){
            Groups.player.each(player -> {
                if(player.team() == target && player.con() != null){
                    Call.clientPacketReliable(player.con(), packet, payload);
                }
            });
        }

        // In single-player the local player may not have a NetConnection.
        if(!Vars.headless && Vars.player != null && Vars.player.team() == target){
            accept(order);
            Sounds.uiNotify.play();
        }
    }

    private static float parseFloat(String value, float fallback){
        try{ return Float.parseFloat(value); }catch(RuntimeException ignored){ return fallback; }
    }

    private static float clamp(float value, float min, float max, float fallback){
        if(Float.isNaN(value) || Float.isInfinite(value)) return fallback;
        return Math.max(min, Math.min(max, value));
    }

    public static void replace(Team sender, int targetTeamId, String text){
        replace(sender, targetTeamId, text, 0.22f, 0.22f, 0.96f);
    }

    public static void replace(Team sender, int targetTeamId, String text,
                               float fadeIn, float fadeOut, float scale){
        if(sender == null || text == null) return;
        String message = text.trim();
        if(message.isEmpty()) return;
        if(message.length() > maxMessageLength) message = message.substring(0, maxMessageLength);
        Team target = Team.get(targetTeamId);
        if(target == null) return;

        for(int i = sent.size - 1; i >= 0; i--){
            if(sent.get(i).targetTeamId == targetTeamId) sent.remove(i);
        }

        float safeFadeIn = clamp(fadeIn, 0f, 30f, 0.22f);
        float safeFadeOut = clamp(fadeOut, 0f, 30f, 0.22f);
        Order order = new Order(++nextId, sender, target.id, message,
            safeFadeIn, safeFadeOut, clamp(scale, 0.1f, 2f, 0.96f));
        sent.add(order);
        persistOrders();

        String payload = encode(order);
        String clearPayload = "replace|" + targetTeamId + "|" + order.id + "|" + safeFadeOut;
        if(Vars.net != null && Vars.net.server() && Groups.player != null){
            Groups.player.each(player -> {
                if(player.team() == target && player.con() != null){
                    Call.clientPacketReliable(player.con(), "deepsea-order-clear-team", clearPayload);
                    Call.clientPacketReliable(player.con(), packet, payload);
                }
            });
        }

        if(!Vars.headless){
            ds.UI.fadeOutTeamOrders(targetTeamId, safeFadeOut);
            if(Vars.player != null && Vars.player.team() == target){
                completeReplacement(order, safeFadeOut);
            }
        }
    }

    public static void resetSenderOrders(int senderTeamId){
        if(Team.get(senderTeamId) == null) return;
        for(int i = sent.size - 1; i >= 0; i--){
            if(sent.get(i).sender.id == senderTeamId) sent.remove(i);
        }
        persistOrders();
        if(!Vars.headless){
            clearReceivedFromSender(senderTeamId);
            Sounds.uiChat.play();
        }
        if(Vars.net != null && Vars.net.server() && Groups.player != null){
            Groups.player.each(player -> {
                if(player.con() != null) Call.clientPacketReliable(player.con(), "deepsea-order-reset-sender", Integer.toString(senderTeamId));
            });
        }
    }

    public static void resetKeepLatest(int teamId, int keepCount){
        if(Team.get(teamId) == null) return;
        keepCount = Math.max(0, Math.min(keepCount, maxOrders));
        int count = 0;
        for(int i = sent.size - 1; i >= 0; i--){
            if(sent.get(i).targetTeamId == teamId){
                count++;
                if(count > keepCount) sent.remove(i);
            }
        }
        persistOrders();

        if(!Vars.headless){
            clearReceivedKeepingLatest(teamId, keepCount);
            Sounds.uiChat.play();
        }

        if(Vars.net != null && Vars.net.server() && Groups.player != null){
            int packetTeamId = teamId;
            int packetKeepCount = keepCount;
            Groups.player.each(player -> {
                if(player.con() != null) Call.clientPacketReliable(player.con(), "deepsea-order-reset-count",
                    packetTeamId + "|" + packetKeepCount);
            });
        }
    }


    private static void sendHistory(Player player){
        if(player == null || player.con() == null) return;
        for(Order order : sent){
            if(order.targetTeamId == player.team().id){
                Call.clientPacketReliable(player.con(), packet, encode(order));
            }
        }
    }

    private static void receive(String payload){
        if(Vars.headless || Vars.player == null || payload == null) return;
        Order order = decode(payload);
        if(order == null || Vars.player.team() == null || Vars.player.team().id != order.targetTeamId) return;
        Float fadeOut = replacementFades.remove(order.id);
        if(fadeOut != null){
            completeReplacement(order, fadeOut);
        }else{
            accept(order);
            Sounds.uiNotify.play();
        }
    }

    private static void completeReplacement(Order order, float fadeOut){
        arc.util.Time.run(fadeOut * 60f, () -> {
            clearReceivedExcept(order.targetTeamId, order.id);
            accept(order);
            Sounds.uiNotify.play();
        });
    }

    private static Order decode(String payload){
        String[] parts = payload.split("\\|", -1);
        if(parts.length != 4 && parts.length != 7) return null;
        try{
            long id = Long.parseLong(parts[0]);
            int senderId = Integer.parseInt(parts[1]);
            int targetId = Integer.parseInt(parts[2]);
            float fadeIn = parts.length == 7 ? clamp(Float.parseFloat(parts[3]), 0f, 30f, 0.22f) : 0.22f;
            float fadeOut = parts.length == 7 ? clamp(Float.parseFloat(parts[4]), 0f, 30f, 0.22f) : 0.22f;
            float scale = parts.length == 7 ? clamp(Float.parseFloat(parts[5]), 0.1f, 2f, 0.96f) : 0.96f;
            String encodedText = parts.length == 7 ? parts[6] : parts[3];
            String text = new String(Base64.getDecoder().decode(encodedText), StandardCharsets.UTF_8);
            Team sender = Team.get(senderId);
            if(sender == null || text.length() > maxMessageLength) return null;
            return new Order(id, sender, targetId, text, fadeIn, fadeOut, scale);
        }catch(IllegalArgumentException ignored){
            // Ignore malformed saved records and packet contents.
            return null;
        }
    }

    private static void loadOrders(){
        sent.clear();
        received.clear();
        nextId = 0L;
        revision++;

        if(Vars.state == null || Vars.state.rules == null || Vars.state.rules.tags == null) return;
        String saved = Vars.state.rules.tags.get(storageKey, "");
        if(saved.isEmpty()) return;

        for(String line : saved.split("\\n")){
            Order order = decode(line);
            if(order == null) continue;
            sent.add(order);
            nextId = Math.max(nextId, order.id);
            if(!Vars.headless && Vars.player != null && Vars.player.team() != null && Vars.player.team().id == order.targetTeamId){
                accept(order);
            }
        }
        if(Vars.net != null && Vars.net.server()) syncLoadedOrders();
    }

    private static void syncLoadedOrders(){
        if(Groups.player == null) return;
        Groups.player.each(player -> {
            if(player.con() != null) sendHistory(player);
        });
    }

    private static void persistOrders(){
        if(Vars.state == null || Vars.state.rules == null) return;
        if(Vars.state.rules.tags == null) Vars.state.rules.tags = new StringMap();
        StringBuilder saved = new StringBuilder();
        for(Order order : sent){
            if(saved.length() > 0) saved.append('\n');
            saved.append(encode(order));
        }
        Vars.state.rules.tags.put(storageKey, saved.toString());
    }

    private static void accept(Order order){
        if(order.sender == null || received.contains(existing -> existing.id == order.id)) return;
        received.add(order);
        while(received.size > maxOrders) received.remove(0);
        revision++;
    }

    private static String encode(Order order){
        String text = Base64.getEncoder().encodeToString(order.text.getBytes(StandardCharsets.UTF_8));
        return order.id + "|" + order.sender.id + "|" + order.targetTeamId + "|" +
            order.fadeInSeconds + "|" + order.fadeOutSeconds + "|" + order.scale + "|" + text;
    }

    public static void resetAllOrders(){
        sent.clear();
        persistOrders();
        clearReceivedAll();
        if(!Vars.headless) Sounds.uiChat.play();

        if(Vars.net != null && Vars.net.server() && Groups.player != null){
            Groups.player.each(player -> {
                if(player.con() != null){
                    Call.clientPacketReliable(player.con(), "deepsea-order-clear-team", "all");
                }
            });
        }
    }

    public static void resetTeamOrders(int teamId){
        if(Team.get(teamId) == null) return;
        for(int i = sent.size - 1; i >= 0; i--){
            if(sent.get(i).targetTeamId == teamId) sent.remove(i);
        }
        persistOrders();

        if(!Vars.headless) clearReceived(teamId);
        if(!Vars.headless) Sounds.uiChat.play();

        if(Vars.net != null && Vars.net.server() && Groups.player != null){
            Groups.player.each(player -> {
                if(player.con() != null){
                    Call.clientPacketReliable(player.con(), "deepsea-order-clear-team", Integer.toString(teamId));
                }
            });
        }
    }

    public static class Order{
        public final long id;
        public final Team sender;
        public final int targetTeamId;
        public final String text;
        public final float fadeInSeconds;
        public final float fadeOutSeconds;
        public final float scale;

        public Order(long id, Team sender, int targetTeamId, String text){
            this(id, sender, targetTeamId, text, 0.22f, 0.22f, 0.96f);
        }

        public Order(long id, Team sender, int targetTeamId, String text, float fadeIn, float fadeOut, float scale){
            this.id = id;
            this.sender = sender;
            this.targetTeamId = targetTeamId;
            this.text = text;
            this.fadeInSeconds = fadeIn;
            this.fadeOutSeconds = fadeOut;
            this.scale = scale;
        }
    }
}
