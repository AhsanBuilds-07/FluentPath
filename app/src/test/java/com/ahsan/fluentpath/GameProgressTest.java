package com.ahsan.fluentpath;

import static org.junit.Assert.assertEquals;

import com.ahsan.fluentpath.game.GameProgressManager;

import org.junit.Test;

/**
 * JVM unit tests for gamified XP level thresholds and rank titles.
 */
public class GameProgressTest {

    @Test
    public void calculateLevelAndRankProgressesAccurately() {
        assertEquals(1, GameProgressManager.calculateLevel(0));
        assertEquals(1, GameProgressManager.calculateLevel(99));
        assertEquals(2, GameProgressManager.calculateLevel(100));
        assertEquals(2, GameProgressManager.calculateLevel(249));
        assertEquals(3, GameProgressManager.calculateLevel(250));
        assertEquals(4, GameProgressManager.calculateLevel(450));

        assertEquals("Word Explorer", GameProgressManager.getRankTitle(1));
        assertEquals("Vocab Builder", GameProgressManager.getRankTitle(2));
        assertEquals("Phrase Pathfinder", GameProgressManager.getRankTitle(3));
        assertEquals("Fluent Speaker", GameProgressManager.getRankTitle(4));
        assertEquals("Expression Master", GameProgressManager.getRankTitle(5));
        assertEquals("Word Grandmaster", GameProgressManager.getRankTitle(6));
    }
}
