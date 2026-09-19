package dev.tizu.hexcessible.accessor;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;

import at.petrak.hexcasting.api.casting.math.HexAngle;
import at.petrak.hexcasting.api.casting.math.HexCoord;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import dev.tizu.hexcessible.Hexcessible;
import dev.tizu.hexcessible.Utils;

public class CastingInterfaceAccessor {
    private static final MethodHandles.Lookup mhLookup = MethodHandles.lookup();
    public static final Class<?> PatternDrawState;
    private static final MethodHandle getDrawState;
    public static final Class<?> JustStartedClass;
    public static final MethodHandle getStartJ;
    private static final Class<?> DrawingClass;
    private static final MethodHandle getStartD;
    private static final MethodHandle getOrientation;
    private static final MethodHandle getPositions;

    static {
        try {
            PatternDrawState = Class.forName("at.petrak.hexcasting.client.gui.GuiSpellcasting$PatternDrawState");
            var priv = MethodHandles.privateLookupIn(GuiSpellcasting.class, mhLookup);
            getDrawState = priv.findGetter(GuiSpellcasting.class, "drawState", PatternDrawState);
            JustStartedClass = Class.forName("at.petrak.hexcasting.client.gui.GuiSpellcasting$PatternDrawState$JustStarted");
            priv = MethodHandles.privateLookupIn(JustStartedClass, mhLookup);
            getStartJ = priv.findGetter(JustStartedClass, "start", HexCoord.class);
            DrawingClass = Class.forName("at.petrak.hexcasting.client.gui.GuiSpellcasting$PatternDrawState$Drawing");
            priv = MethodHandles.privateLookupIn(DrawingClass, mhLookup);
            getStartD = priv.findGetter(DrawingClass, "start", HexCoord.class);
            getOrientation = priv.findGetter(DrawingClass, "orientation", HexDir.class);
            getPositions = priv.findGetter(DrawingClass, "positions", java.util.List.class);
        } catch (NoSuchFieldException | ClassNotFoundException | IllegalAccessException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final GuiSpellcasting inst;
    public CastingInterfaceAccessor(GuiSpellcasting inst) { this.inst = inst; }

    public State getState() {
        try {
            Object drawState = getDrawState.invoke(inst);
            return switch (drawState.getClass().getSimpleName()) {
                case "BetweenPatterns" -> State.BETWEENPATTERNS;
                case "JustStarted" -> State.JUSTSTARTED;
                case "Drawing" -> State.DRAWING;
                default -> throw new IllegalStateException();
            };
        } catch (Throwable e) {
            Hexcessible.LOGGER.error("Failed to get CastUI state", e);
            return State.BETWEENPATTERNS;
        }
    }
    public enum State { BETWEENPATTERNS, JUSTSTARTED, DRAWING }

    public HexCoord getStart() {
        try {
            return switch (getState()) {
                case JUSTSTARTED -> (HexCoord) getStartJ.invoke(getDrawState.invoke(inst));
                case DRAWING -> (HexCoord) getStartD.invoke(getDrawState.invoke(inst));
                default -> throw new IllegalStateException();
            };
        } catch (Throwable e) {
            Hexcessible.LOGGER.error("Failed to get CastUI drawing state", e);
            return null;
        }
    }

    /**
     * Reconstruct from Drawing.positions rather than calling Builder.build(): build() is not a
     * read-only observation point for a partially-filled builder. This preserves active mouse
     * drawing while avoiding mutation or duplicate segments in the provider builder.
     */
    @SuppressWarnings("unchecked")
    public HexPattern getPattern() {
        try {
            Object drawing = getDrawState.invoke(inst);
            var orientation = (HexDir) getOrientation.invoke(drawing);
            var positions = (java.util.List<HexCoord>) getPositions.invoke(drawing);
            var angles = new ArrayList<HexAngle>();
            for (var i = 1; i + 1 < positions.size(); i++) {
                var prior = positions.get(i - 1).immediateDelta(positions.get(i));
                var next = positions.get(i).immediateDelta(positions.get(i + 1));
                if (prior == null || next == null) throw new IllegalStateException("Non-adjacent Drawing positions");
                angles.add(next.angleFrom(prior));
            }
            return Utils.pattern(orientation, angles);
        } catch (Throwable e) {
            Hexcessible.LOGGER.error("Failed to get CastUI drawing state", e);
            return null;
        }
    }
}