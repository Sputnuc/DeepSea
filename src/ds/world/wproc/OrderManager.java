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

import ds.content.DSSounds;
import mindustry.gen.Sounds;

public final class OrderManager {
    private static final String packet = "deepsea-order";

    private static final String storageKey = "deepsea-orders";
    private static final int maxOrders = 100;
    private static final int maxMessageLength = 256;

    public static final Seq<Order> received = new Seq<>();
    private static final Seq<Order> sent = new Seq<>();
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
            if(payload.equals("all")){
                received.clear();
                revision++;
            }else{
                try{
                    clearReceived(Integer.parseInt(payload));
                }catch(NumberFormatException ignored){
                    return;
                }
            }
            Sounds.uiChat.play();
        });
    }

    public static boolean hasOrdersFor(int teamId){
        for(Order order : received){
            if(order.targetTeamId == teamId) return true;
        }
        return false;
    }

    private static void clearReceived(int teamId){
        for(int i = received.size - 1; i >= 0; i--){
            if(received.get(i).targetTeamId == teamId) received.remove(i);
        }
        revision++;
    }

    public static void send(Team sender, int targetTeamId, String text){
        if(sender == null || text == null) return;
        String message = text.trim();
        if(message.isEmpty()) return;
        if(message.length() > maxMessageLength) message = message.substring(0, maxMessageLength);

        Team target = Team.get(targetTeamId);
        if(target == null) return;

        Order order = new Order(++nextId, sender, target.id, message);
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
        accept(order);
        Sounds.uiNotify.play();
    }

    private static Order decode(String payload){
        String[] parts = payload.split("\\|", 4);
        if(parts.length != 4) return null;
        try{
            long id = Long.parseLong(parts[0]);
            int senderId = Integer.parseInt(parts[1]);
            int targetId = Integer.parseInt(parts[2]);
            String text = new String(Base64.getDecoder().decode(parts[3]), StandardCharsets.UTF_8);
            Team sender = Team.get(senderId);
            if(sender == null || text.length() > maxMessageLength) return null;
            return new Order(id, sender, targetId, text);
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
        return order.id + "|" + order.sender.id + "|" + order.targetTeamId + "|" + text;
    }

    public static void resetAllOrders(){
        sent.clear();
        persistOrders();
        received.clear();
        revision++;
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

        public Order(long id, Team sender, int targetTeamId, String text){
            this.id = id;
            this.sender = sender;
            this.targetTeamId = targetTeamId;
            this.text = text;
        }
    }
}
