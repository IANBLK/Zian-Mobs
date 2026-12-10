package com.ianblk.zianmobs.core;

import static org.junit.jupiter.api.Assertions.*;

import com.ianblk.zianmobs.core.Definitions.MobSpec;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MobScaleTest {
    @Test void rangeIsHalfToEight() {
        assertTrue(MobScale.valid(0.5) && MobScale.valid(1) && MobScale.valid(8));
        assertFalse(MobScale.valid(0.49) || MobScale.valid(8.01) || MobScale.valid(Double.NaN) || MobScale.valid(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> MobScale.require(9));
        assertThrows(IllegalArgumentException.class, () -> MobScale.require(0));
        assertEquals(2.5, MobScale.require(2.5));
    }

    @Test void warnsOnlyAboveRecommended() {
        assertFalse(MobScale.aboveRecommended(3));
        assertTrue(MobScale.aboveRecommended(3.5));
        assertFalse(MobScale.aboveRecommended(9));
    }

    @Test void readingAdjustsInsteadOfBreaking() {
        assertEquals(1.0, MobScale.normalize(0, "m"));
        assertEquals(8.0, MobScale.normalize(50, "m"));
        assertEquals(0.5, MobScale.normalize(0.1, "m"));
        assertEquals(1.0, MobScale.normalize(Double.NaN, "m"));
        assertEquals(2.0, MobScale.normalize(2, "m"));
    }

    @Test void oldConfigWithoutScaleReadsAsOne() {
        var old = "{\"id\":\"a\",\"name\":\"A\",\"entity\":\"minecraft:zombie\",\"health\":20,\"damage\":1,\"armor\":0,\"toughness\":0,\"knockback\":0,\"effects\":[],\"equipment\":{},\"loot\":\"\",\"boss\":false}";
        assertEquals(1.0, AtomicJson.GSON.fromJson(old, MobSpec.class).scale());
        var edited = old.replace("\"boss\":false", "\"boss\":false,\"scale\":99");
        assertEquals(8.0, AtomicJson.GSON.fromJson(edited, MobSpec.class).scale());
    }

    @Test void scaleSurvivesRoundTripAndEquip() {
        var mob = new MobSpec("a", "A", "minecraft:zombie", 20, 1, 0, 0, 0, List.of(), Map.of(), "", false, 2.5);
        assertEquals(2.5, AtomicJson.GSON.fromJson(AtomicJson.GSON.toJson(mob), MobSpec.class).scale());
        assertEquals(2.5, mob.equip("head", "x").scale());
    }
}
