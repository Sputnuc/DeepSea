package ds.world.wproc;

import ds.UI;
import mindustry.Vars;
import mindustry.gen.Call;
import mindustry.gen.Groups;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class CutsceneManager {
    private static final String packet = "deepsea-cutscene";

    private CutsceneManager(){
    }

    public static void initClient(){
        if(Vars.headless || Vars.netClient == null) return;
        Vars.netClient.addPacketHandler(packet, payload -> {
            if(payload == null) return;
            try{
                String[] parts = payload.split("\\|", 6);
                String text = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
                float cps = parts.length > 1 ? Float.parseFloat(parts[1]) : 28f;
                float hold = parts.length > 2 ? Float.parseFloat(parts[2]) : 2f;
                float fadeIn = parts.length > 3 ? Float.parseFloat(parts[3]) : 0.20f;
                float fadeOut = parts.length > 4 ? Float.parseFloat(parts[4]) : 0.40f;
                float interval = parts.length > 5 ? Float.parseFloat(parts[5]) : 0f;
                UI.message(text, cps, hold, fadeIn, fadeOut, interval);
            }catch(RuntimeException ignored){
                // Ignore malformed packet payloads.
            }
        });
    }

    public static void show(String text, float charactersPerSecond, float holdSeconds){
        show(text, charactersPerSecond, holdSeconds, 0.20f, 0.40f, 0f);
    }

    public static void show(String text, float charactersPerSecond, float holdSeconds,
                            float fadeInSeconds, float fadeOutSeconds, float intervalSeconds){
        if(text == null || text.isEmpty()) return;

        if(Vars.net != null && Vars.net.server()){
            String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(text.getBytes(StandardCharsets.UTF_8));
            String payload = encoded + "|" + charactersPerSecond + "|" + holdSeconds + "|" + fadeInSeconds
                + "|" + fadeOutSeconds + "|" + intervalSeconds;

            if(Groups.player != null){
                Groups.player.each(player -> {
                    if(player.con() != null) Call.clientPacketReliable(player.con(), packet, payload);
                });
            }
            if(!Vars.headless && Vars.player != null && Vars.player.con() == null){
                UI.message(text, charactersPerSecond, holdSeconds, fadeInSeconds, fadeOutSeconds, intervalSeconds);
            }
        }else if(Vars.net == null || !Vars.net.client()){
            if(!Vars.headless) UI.message(text, charactersPerSecond, holdSeconds, fadeInSeconds, fadeOutSeconds, intervalSeconds);

        }
    }
}
