package ds.content;

import arc.Events;
import arc.audio.Music;
import arc.func.Cons;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import ds.DSSetting;
import ds.content.planets.DSPlanets;
import mindustry.Vars;
import mindustry.audio.SoundControl;
import mindustry.game.EventType;

import java.lang.reflect.Field;

import static mindustry.Vars.state;

public class DSSoundControl extends SoundControl {
    private Music requestedTrack;

    public static void install() {
        if (Vars.control.sound instanceof DSSoundControl) return;

        SoundControl original = Vars.control.sound;
        DSSoundControl replacement = new DSSoundControl();
        replacement.reload();

        original.stop();
        original.ambientMusic.clear();
        original.darkMusic.clear();
        original.bossMusic.clear();
        removeOriginalListeners(original);
        Vars.control.sound = replacement;
    }

    private static void removeOriginalListeners(SoundControl original) {
        try {
            Field field = Events.class.getDeclaredField("events");
            field.setAccessible(true);

            @SuppressWarnings("unchecked")
            ObjectMap<Object, Seq<Cons<?>>> events = (ObjectMap<Object, Seq<Cons<?>>>)field.get(null);
            removeListeners(events, EventType.ClientLoadEvent.class, original);
            removeListeners(events, EventType.WaveEvent.class, original);
            removeListeners(events, EventType.ResetEvent.class, original);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to detach vanilla SoundControl event handlers", e);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void removeListeners(ObjectMap<Object, Seq<Cons<?>>> events, Class<?> eventType, SoundControl owner) throws IllegalAccessException {
        Seq<Cons<?>> listeners = events.get(eventType);
        if (listeners == null) return;

        for (Cons<?> listener : listeners.copy()) {
            if (captures(listener, owner)) {
                Events.remove((Class)eventType, (Cons)listener);
            }
        }
    }

    private static boolean captures(Cons<?> listener, SoundControl owner) throws IllegalAccessException {
        for (Field field : listener.getClass().getDeclaredFields()) {
            if (field.getType() == SoundControl.class) {
                field.setAccessible(true);
                if (field.get(listener) == owner) return true;
            }
        }
        return false;
    }

    @Override
    protected void reload() {
        super.reload();
        DSMusicLoader.load();
    }

    @Override
    public void update() {
        super.update();
        if (requestedTrack != null) {
            super.play(requestedTrack);
        }
        DSMusicLoader.deepSeaMusic = state.isGame() && isDeepSeaWorld();
        DSMusicLoader.vanillaMusic = !DSSetting.getOnlyModMus();
    }

    public void fadeTo(Music target) {
        if (target == null) throw new IllegalArgumentException("Target music cannot be null");
        requestedTrack = target;
        silenced = false;
    }

    public void resumePlaylist() {
        requestedTrack = null;
        silenced = false;
    }

    @Override
    protected void playOnce(Music music) {
        if (requestedTrack == null) super.playOnce(music);
    }

    @Override
    public void playRandom() {
        if (requestedTrack != null) return;

        Seq<Music> playlist;
        if (isDeepSeaWorld() && isCalm()) {
            playlist = getAmbientMusic();
        } else if (state.boss() != null) {
            playlist = getBossMusic();
        } else if (isDark()) {
            playlist = getDarkMusic();
        } else {
            playlist = getAmbientMusic();
        }

        playOnce(playlist.random(lastRandomPlayed));
    }

    @Override
    protected Seq<Music> getAmbientMusic() {
        if (!isDeepSeaWorld()) return super.getAmbientMusic();

        Seq<Music> custom = isCalm() ? DSMusicLoader.dsCalmM : DSMusicLoader.dsActM;
        return getPlaylist(custom, super.getAmbientMusic());
    }

    @Override
    protected Seq<Music> getDarkMusic() {
        if (!isDeepSeaWorld()) return super.getDarkMusic();
        return getPlaylist(DSMusicLoader.dsDarkM, super.getDarkMusic());
    }

    @Override
    protected Seq<Music> getBossMusic() {
        if (!isDeepSeaWorld()) return super.getBossMusic();
        return getPlaylist(DSMusicLoader.dsBossM, super.getBossMusic());
    }

    private Seq<Music> getPlaylist(Seq<Music> custom, Seq<Music> original) {
        Seq<Music> result = new Seq<>();
        if (custom != null) result.addAll(custom);
        if (!DSSetting.getOnlyModMus()) result.addAll(original);
        return result;
    }

    private boolean isDeepSeaWorld() {
        return state.rules.planet == DSPlanets.obj312;
    }

    private boolean isCalm() {
        if (!state.rules.waves || state.rules.infiniteResources || state.rules.editor) return true;
        return state.isCampaign() && state.getSector() != null && state.getSector().isCaptured();
    }
}
