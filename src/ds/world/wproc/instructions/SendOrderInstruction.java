package ds.world.wproc.instructions;

import arc.util.Time;
import ds.world.wproc.CutsceneManager;
import ds.world.wproc.OrderManager;
import mindustry.game.Team;
import mindustry.logic.LExecutor;

public class SendOrderInstruction implements LExecutor.LInstruction {
    private static final float charactersPerSecondDefault = 28f;
    private static final float holdSecondsDefault = 2f;
    private static final float fadeInSecondsDefault = 0.20f;
    private static final float fadeOutSecondsDefault = 0.40f;
    private final boolean replaceOrder;
    private final float charactersPerSecond;
    private final float holdSeconds;
    private final float fadeInSeconds;
    private final float fadeOutSeconds;
    private final float intervalSeconds;
    private final int targetTeamId;
    private final String message;
    private final boolean globalAnnouncement;
    private final boolean useBuffer;
    private final int senderTeamId;
    private final float orderFadeInSeconds;
    private final float orderFadeOutSeconds;
    private final float orderScale;
    private float nextAllowedTime;

    public SendOrderInstruction(int targetTeamId, String message){
        this(targetTeamId, message, false, false, false, charactersPerSecondDefault, holdSecondsDefault,
            fadeInSecondsDefault, fadeOutSecondsDefault, 0f);
    }

    public SendOrderInstruction(int targetTeamId, String message, boolean globalAnnouncement, boolean useBuffer){
        this(targetTeamId, message, globalAnnouncement, useBuffer, false, charactersPerSecondDefault,
            holdSecondsDefault, fadeInSecondsDefault, fadeOutSecondsDefault, 0f);
    }

    public SendOrderInstruction(int targetTeamId, String message, boolean globalAnnouncement, boolean useBuffer,
                                boolean replaceOrder, float charactersPerSecond, float holdSeconds,
                                float fadeInSeconds, float fadeOutSeconds, float intervalSeconds){
        this.targetTeamId = targetTeamId;
        this.message = message;
        this.globalAnnouncement = globalAnnouncement;
        this.useBuffer = useBuffer;
        this.replaceOrder = replaceOrder;
        this.charactersPerSecond = charactersPerSecond;
        this.holdSeconds = holdSeconds;
        this.fadeInSeconds = fadeInSeconds;
        this.fadeOutSeconds = fadeOutSeconds;
        this.intervalSeconds = intervalSeconds;
        this.senderTeamId = -1;
        this.orderFadeInSeconds = 0f;
        this.orderFadeOutSeconds = 0f;
        this.orderScale = 1f;
    }

    public SendOrderInstruction(int targetTeamId, String message, boolean globalAnnouncement, boolean useBuffer,
                                boolean replaceOrder, float charactersPerSecond, float holdSeconds,
                                float fadeInSeconds, float fadeOutSeconds, float intervalSeconds,
                                int senderTeamId, float orderFadeInSeconds, float orderFadeOutSeconds, float orderScale){
        this.targetTeamId = targetTeamId;
        this.message = message;
        this.globalAnnouncement = globalAnnouncement;
        this.useBuffer = useBuffer;
        this.replaceOrder = replaceOrder;
        this.charactersPerSecond = charactersPerSecond;
        this.holdSeconds = holdSeconds;
        this.fadeInSeconds = fadeInSeconds;
        this.fadeOutSeconds = fadeOutSeconds;
        this.intervalSeconds = intervalSeconds;
        this.senderTeamId = senderTeamId;
        this.orderFadeInSeconds = orderFadeInSeconds;
        this.orderFadeOutSeconds = orderFadeOutSeconds;
        this.orderScale = orderScale;
    }

    @Override
    public void run(LExecutor executor){
        if(Time.time < nextAllowedTime) return;

        String text = useBuffer ? executor.textBuffer.toString() : message;
        if(text == null || text.trim().isEmpty()) return;

        if(globalAnnouncement){
            CutsceneManager.show(text, charactersPerSecond, holdSeconds, fadeInSeconds, fadeOutSeconds, intervalSeconds);
            if(useBuffer) executor.textBuffer.setLength(0);
            float typeTime = charactersPerSecond > 0f ? text.length() / charactersPerSecond : 0f;
            nextAllowedTime = Time.time + (typeTime + holdSeconds + intervalSeconds + fadeOutSeconds) * 60f;
        }else{
            if(executor.team == null || Team.get(targetTeamId) == null) return;
            Team sender = senderTeamId >= 0 ? Team.get(senderTeamId) : executor.team;
            if(sender == null) return;
            if(replaceOrder) OrderManager.replace(sender, targetTeamId, text,
                orderFadeInSeconds, orderFadeOutSeconds, orderScale);
            else OrderManager.send(sender, targetTeamId, text,
                orderFadeInSeconds, orderFadeOutSeconds, orderScale);
            if(useBuffer) executor.textBuffer.setLength(0);
            nextAllowedTime = Time.time + 60f;
        }
    }
}