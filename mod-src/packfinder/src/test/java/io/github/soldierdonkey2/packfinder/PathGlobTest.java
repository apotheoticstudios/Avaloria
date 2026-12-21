package io.github.soldierdonkey2.packfinder;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathGlobTest {
    private static boolean matches(String glob, String path) {
        return PathGlob.compile(glob).matcher(path).matches();
    }

    @Test
    void starStaysInOneFolder() {
        assertTrue(matches("assets/*/textures/a.png", "assets/minecraft/textures/a.png"));
        assertTrue(matches("cem/spider*", "cem/spider_animations.jpm"));
        assertFalse(matches("cem/spider*", "cem/cave_spider.jem"));
        assertFalse(matches("assets/*.png", "assets/minecraft/a.png"));
        assertFalse(matches("a?b", "a/b"));
    }

    @Test
    void doubleStarCrossesFolders() {
        assertTrue(matches("assets/**", "assets/minecraft/textures/a.png"));
        assertTrue(matches("assets/**/a.png", "assets/a.png"));
        assertTrue(matches("assets/**/a.png", "assets/x/y/a.png"));
        assertFalse(matches("assets/**/a.png", "assets/x/ba.png"));
    }

    @Test
    void otherCharactersAreLiteral() {
        assertTrue(matches("a (1)+[2].png", "a (1)+[2].png"));
        assertFalse(matches("a.png", "abpng"));
    }

    @Test
    void filterNeverHidesPackMcmeta() {
        PackFilter filter = new PackFilter(List.of("**"));
        assertTrue(filter.hides("pack.png"));
        assertFalse(filter.hides("pack.mcmeta"));
    }
}
