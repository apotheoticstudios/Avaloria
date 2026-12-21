package io.github.soldierdonkey2.packfinder;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobTest {
    @Test
    void plainNamesMatchExactly() {
        assertTrue(Glob.matches("a.zip", "a.zip"));
        assertFalse(Glob.matches("a.zip", "a.zip2"));
        assertFalse(Glob.isPattern("Excalibur Curios  Accessories 1.3 Hotfix 1.zip"));
    }

    @Test
    void starAndQuestionMark() {
        assertTrue(Glob.matches("FreshAnimations_*.zip", "FreshAnimations_v1.10.3_SoulrendFix.zip"));
        assertTrue(Glob.matches("Excalibur*", "Excalibur"));
        assertFalse(Glob.matches("Excalibur_*.zip", "Excalibur-FTB-V1.zip"));
        assertTrue(Glob.matches("v1.?.zip", "v1.2.zip"));
        assertFalse(Glob.matches("v1.?.zip", "v1.10.zip"));
    }

    @Test
    void regexCharactersAreLiteral() {
        assertTrue(Glob.matches("[1.6] Enhanced Boss Bars*", "[1.6] Enhanced Boss Bars.zip"));
        assertFalse(Glob.matches("a.b*", "axb.zip"));
        assertTrue(Glob.matches("EFM_Traveloptics-armors-patch(v*).zip", "EFM_Traveloptics-armors-patch(v1.3).zip"));
        assertTrue(Glob.matches("DeathFX+Audio-*.zip", "DeathFX+Audio-v2.zip"));
    }

    @Test
    void matchingIsCaseSensitive() {
        assertFalse(Glob.matches("excalibur*", "Excalibur_V1.21.10.zip"));
    }
}
