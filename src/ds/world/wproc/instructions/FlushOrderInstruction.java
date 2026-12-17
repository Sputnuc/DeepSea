package ds.world.wproc.instructions;

import arc.util.Time;
import ds.world.wproc.CutsceneManager;
import mindustry.logic.LExecutor;

public class FlushOrderInstruction implements LExecutor.LInstruction {
    private final float charactersPerSecond;
    private final float holdSeconds;
    private final float fadeInSeconds;
    private final float fadeOutSeconds;
    private final float intervalSeconds;
    private float nextAllowedTime;

    public FlushOrderInstruction(){
        this(28f, 2f, 0.20f, 0.40f, 0f);
    }

    public FlushOrderInstruction(float charactersPerSecond, float holdSeconds,
                                 float fadeInSeconds, float fadeOutSeconds, float intervalSeconds){
        this.charactersPerSecond = charactersPerSecond;
        this.holdSeconds = holdSeconds;
        this.fadeInSeconds = fadeInSeconds;
        this.fadeOutSeconds = fadeOutSeconds;
        this.intervalSeconds = intervalSeconds;
    }

    @Override
    public void run(LExecutor executor){
        StringBuilder buffer = executor.textBuffer;
        if(buffer.length() == 0 || Time.time < nextAllowedTime) return;

        String text = buffer.toString();
        buffer.setLength(0);
        CutsceneManager.show(text, charactersPerSecond, holdSeconds, fadeInSeconds, fadeOutSeconds, intervalSeconds);
        float typeTime = charactersPerSecond > 0f ? text.length() / charactersPerSecond : 0f;
        nextAllowedTime = Time.time + (typeTime + holdSeconds + intervalSeconds + fadeOutSeconds) * 60f;
    }
}