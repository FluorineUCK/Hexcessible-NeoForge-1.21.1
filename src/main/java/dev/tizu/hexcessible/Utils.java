package dev.tizu.hexcessible;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.storage.LevelResource;
import at.petrak.hexcasting.api.casting.math.HexAngle;
import at.petrak.hexcasting.api.casting.math.HexCoord;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.casting.math.HexSignature;

public class Utils {
    private Utils() {}

    public static int fluffySearch(String query, String candidate) {
        if (query == null || candidate == null || query.isEmpty()) return 0;
        var q = query.toLowerCase();
        var c = candidate.toLowerCase();
        var score = 0;
        var consecutive = 0;
        var qi = 0;
        for (int ci = 0; ci < c.length() && qi < q.length(); ci++) {
            if (q.charAt(qi) == c.charAt(ci)) { score += 10 + consecutive * 5; consecutive++; qi++; }
            else consecutive = 0;
        }
        if (!candidate.isEmpty() && candidate.toLowerCase().startsWith(q)) score += 15;
        return qi == q.length() ? score : 0;
    }

    /** Copies the immutable provider signature into a normal list for UI state. */
    public static List<HexAngle> angles(HexPattern pattern) {
        var result = new ArrayList<HexAngle>();
        pattern.getSignature().forEach(result::add);
        return result;
    }

    /** Constructs a pattern without imposing extra validation on persisted or upstream-defined signatures. */
    public static HexPattern pattern(HexDir orientation, List<HexAngle> angles) {
        return new HexPattern(orientation, HexSignature.fromAnglesStringUnchecked(angle(angles)));
    }

    public static HexDir finalDir(HexPattern pattern) {
        var dir = pattern.getOrientation();
        for (var angle : pattern.getSignature()) dir = dir.rotatedBy(angle);
        return dir;
    }

    /** Uses HexSignature.Builder's checked edge tracking, matching the provider's drawing rejection semantics. */
    public static boolean isValidPattern(List<HexAngle> angles) {
        var builder = new HexSignature.Builder();
        try {
            for (var angle : angles) builder.addAngle(angle);
            return true;
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static HexCoord finalPos(HexCoord start, HexPattern pattern) {
        var dir = pattern.getOrientation();
        start = start.plus(dir);
        for (var angle : pattern.getSignature()) { dir = dir.rotatedBy(angle); start = start.plus(dir); }
        return start;
    }

    public static HexAngle angle(char c) {
        return switch (Character.toLowerCase(c)) {
            case 'q' -> HexAngle.LEFT; case 'w' -> HexAngle.FORWARD; case 'e' -> HexAngle.RIGHT;
            case 'a' -> HexAngle.LEFT_BACK; case 's' -> HexAngle.BACK; case 'd' -> HexAngle.RIGHT_BACK;
            default -> throw new IllegalStateException(c + " invalid");
        };
    }

    /** q/e/a/d/z/c select absolute compass directions; return their turn from lastDir. */
    public static HexAngle angle(char c, HexDir lastDir) {
        return switch (Character.toLowerCase(c)) {
            case 'q' -> HexDir.NORTH_WEST.angleFrom(lastDir); case 'e' -> HexDir.NORTH_EAST.angleFrom(lastDir);
            case 'a' -> HexDir.WEST.angleFrom(lastDir); case 'd' -> HexDir.EAST.angleFrom(lastDir);
            case 'z' -> HexDir.SOUTH_WEST.angleFrom(lastDir); case 'c' -> HexDir.SOUTH_EAST.angleFrom(lastDir);
            default -> throw new IllegalStateException(c + " invalid");
        };
    }

    public static char absAngle(HexDir dir) {
        return switch (dir) {
            case NORTH_WEST -> 'q'; case NORTH_EAST -> 'e'; case WEST -> 'a'; case EAST -> 'd';
            case SOUTH_WEST -> 'z'; case SOUTH_EAST -> 'c';
        };
    }

    public static List<HexAngle> angle(String angles) { return angles.chars().mapToObj(c -> angle((char) c)).toList(); }
    public static String angle(HexAngle angle) { return switch (angle) {
        case LEFT -> "q"; case FORWARD -> "w"; case RIGHT -> "e"; case LEFT_BACK -> "a"; case BACK -> "s"; case RIGHT_BACK -> "d"; }; }
    public static String angle(List<HexAngle> angles) { return angles.stream().map(Utils::angle).reduce("", String::concat); }
    public static String angle(List<HexAngle> angles, boolean uppercase) { return uppercase ? angle(angles).toUpperCase() : angle(angles); }
    public static HexDir[] hexDirs() { return HexDir.values(); }
    public static HexDir[] hexDirs(HexDir start) { var dirs = new HexDir[HexDir.values().length]; for (var i = 0; i < dirs.length; i++) dirs[i] = HexDir.values()[(start.ordinal() + i) % dirs.length]; return dirs; }

    private static final String WORLD_CONTEXT_RGX = "[^a-zA-Z0-9]";
    public static String getWorldContext() {
        var solo = Minecraft.getInstance().getSingleplayerServer();
        if (solo != null) return solo.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString().replaceAll(WORLD_CONTEXT_RGX, "_");
        var multi = Minecraft.getInstance().getCurrentServer();
        return multi != null ? "multiplayer__" + multi.name.replaceAll(WORLD_CONTEXT_RGX, "_") : "unknown__";
    }
}