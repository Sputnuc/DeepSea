package ds.content;

import arc.audio.Music;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.Vars;

public class DSMusicLoader {
    public static Seq<Music> dsCalmM = new Seq<>();
    public static Seq<Music> dsActM = new Seq<>();
    public static Seq<Music> dsDarkM = new Seq<>();
    public static Seq<Music> dsBossM = new Seq<>();
    public static Seq<Music> dsEventsM = new Seq<>();

    public static  String[] dsCalmList = {"quiet-odes"};
    public static String[] dsActList = {"in-the-depth", "water-act"};
    public static String[] dsDarkList = {"surrounded-by-water", "rec_234", "depths"};
    public static String[] dsBossList = {};


    public static boolean deepSeaMusic = true;
    public static boolean vanillaMusic = true;

    public static void load(){
        dsCalmM = loadMultiple(dsCalmList, "calm");
        dsActM = loadMultiple(dsActList, "act");
        dsDarkM = loadMultiple(dsDarkList, "dark");
        dsBossM = loadMultiple(dsBossList, "boss");
    }

    public static Seq<Music> loadMultiple(String[] filenames, String folder) {
        Seq<Music> result = new Seq<>();

        for (String filename : filenames) {
            Music music = Vars.tree.loadMusic(folder + "/" + filename);
            if (music != null) {
                result.add(music);
            } else {
                Log.warn("Failed to load music: " + filename);
            }
        }
        return result;
    }

    public static boolean isDeepSeaMusic(){
        return deepSeaMusic;
    }

    public static boolean bothMusic(){
        return deepSeaMusic && vanillaMusic;
    }
}
