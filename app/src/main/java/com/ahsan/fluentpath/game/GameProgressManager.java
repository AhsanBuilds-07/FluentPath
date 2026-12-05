package com.ahsan.fluentpath.game;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Manages FluentPath's game progression system: XP, Levels, Rank titles,
 * Daily Quests, and first-launch interactive tutorial status.
 */
public class GameProgressManager {

    public static final int XP_LEARN_WORD = 15;
    public static final int XP_DICTIONARY_LOOKUP = 5;
    public static final int XP_CORRECT_ANSWER = 10;
    public static final int XP_SESSION_BONUS = 25;
    public static final int XP_FLASHCARD_REVIEW = 5;

    public static final int TARGET_QUEST_WORDS = 3;
    public static final int TARGET_QUEST_LOOKUPS = 2;
    public static final int TARGET_QUEST_GAMES = 1;

    public static final int REWARD_QUEST_WORDS = 30;
    public static final int REWARD_QUEST_LOOKUPS = 20;
    public static final int REWARD_QUEST_GAMES = 30;

    private static final String PREFS_NAME = "fluentpath_game_prefs";
    private static final String KEY_TOTAL_XP = "total_xp";
    private static final String KEY_HAS_SEEN_TUTORIAL = "has_seen_tutorial_v1";

    private static final String KEY_QUEST_DATE = "quest_date";
    private static final String KEY_QUEST_WORDS = "quest_words";
    private static final String KEY_QUEST_LOOKUPS = "quest_lookups";
    private static final String KEY_QUEST_GAMES = "quest_games";
    private static final String KEY_QUEST_WORDS_CLAIMED = "quest_words_claimed";
    private static final String KEY_QUEST_LOOKUPS_CLAIMED = "quest_lookups_claimed";
    private static final String KEY_QUEST_GAMES_CLAIMED = "quest_games_claimed";

    public static class XpAwardResult {
        private final int awardedXp;
        private final int totalXp;
        private final int oldLevel;
        private final int newLevel;
        private final boolean leveledUp;
        private final String rankTitle;
        private final String questCompletedName;

        public XpAwardResult(
                int awardedXp,
                int totalXp,
                int oldLevel,
                int newLevel,
                boolean leveledUp,
                String rankTitle,
                String questCompletedName
        ) {
            this.awardedXp = awardedXp;
            this.totalXp = totalXp;
            this.oldLevel = oldLevel;
            this.newLevel = newLevel;
            this.leveledUp = leveledUp;
            this.rankTitle = rankTitle;
            this.questCompletedName = questCompletedName;
        }

        public int getAwardedXp() {
            return awardedXp;
        }

        public int getTotalXp() {
            return totalXp;
        }

        public int getOldLevel() {
            return oldLevel;
        }

        public int getNewLevel() {
            return newLevel;
        }

        public boolean isLeveledUp() {
            return leveledUp;
        }

        public String getRankTitle() {
            return rankTitle;
        }

        public String getQuestCompletedName() {
            return questCompletedName;
        }
    }

    public static class GameSnapshot {
        private final int totalXp;
        private final int level;
        private final String rankTitle;
        private final int xpIntoLevel;
        private final int xpForNextLevel;
        private final int questWords;
        private final int questLookups;
        private final int questGames;

        public GameSnapshot(
                int totalXp,
                int level,
                String rankTitle,
                int xpIntoLevel,
                int xpForNextLevel,
                int questWords,
                int questLookups,
                int questGames
        ) {
            this.totalXp = totalXp;
            this.level = level;
            this.rankTitle = rankTitle;
            this.xpIntoLevel = xpIntoLevel;
            this.xpForNextLevel = xpForNextLevel;
            this.questWords = questWords;
            this.questLookups = questLookups;
            this.questGames = questGames;
        }

        public int getTotalXp() {
            return totalXp;
        }

        public int getLevel() {
            return level;
        }

        public String getRankTitle() {
            return rankTitle;
        }

        public int getXpIntoLevel() {
            return xpIntoLevel;
        }

        public int getXpForNextLevel() {
            return xpForNextLevel;
        }

        public int getQuestWords() {
            return questWords;
        }

        public int getQuestLookups() {
            return questLookups;
        }

        public int getQuestGames() {
            return questGames;
        }

        public int getCompletedQuestCount() {
            int done = 0;
            if (questWords >= TARGET_QUEST_WORDS) done++;
            if (questLookups >= TARGET_QUEST_LOOKUPS) done++;
            if (questGames >= TARGET_QUEST_GAMES) done++;
            return done;
        }
    }

    private final SharedPreferences prefs;

    public GameProgressManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean hasSeenTutorial() {
        return prefs.getBoolean(KEY_HAS_SEEN_TUTORIAL, false);
    }

    public void markTutorialSeen() {
        prefs.edit().putBoolean(KEY_HAS_SEEN_TUTORIAL, true).apply();
    }

    public GameSnapshot getSnapshot() {
        ensureTodayQuestState();
        int totalXp = prefs.getInt(KEY_TOTAL_XP, 0);
        int level = calculateLevel(totalXp);
        int levelStartXp = getMinXpForLevel(level);
        int span = getXpSpanForLevel(level);
        int intoLevel = Math.max(0, totalXp - levelStartXp);
        return new GameSnapshot(
                totalXp,
                level,
                getRankTitle(level),
                intoLevel,
                span,
                prefs.getInt(KEY_QUEST_WORDS, 0),
                prefs.getInt(KEY_QUEST_LOOKUPS, 0),
                prefs.getInt(KEY_QUEST_GAMES, 0)
        );
    }

    public synchronized XpAwardResult awardXp(int amount) {
        return awardXpInternal(amount, null);
    }

    public synchronized XpAwardResult recordWordLearned() {
        ensureTodayQuestState();
        int count = prefs.getInt(KEY_QUEST_WORDS, 0) + 1;
        boolean claimed = prefs.getBoolean(KEY_QUEST_WORDS_CLAIMED, false);
        int totalAward = XP_LEARN_WORD;
        String completedQuest = null;

        SharedPreferences.Editor editor = prefs.edit().putInt(KEY_QUEST_WORDS, count);
        if (!claimed && count >= TARGET_QUEST_WORDS) {
            editor.putBoolean(KEY_QUEST_WORDS_CLAIMED, true);
            totalAward += REWARD_QUEST_WORDS;
            completedQuest = "Daily Word Learner";
        }
        editor.apply();
        return awardXpInternal(totalAward, completedQuest);
    }

    public synchronized XpAwardResult recordDictionaryLookup() {
        ensureTodayQuestState();
        int count = prefs.getInt(KEY_QUEST_LOOKUPS, 0) + 1;
        boolean claimed = prefs.getBoolean(KEY_QUEST_LOOKUPS_CLAIMED, false);
        int totalAward = XP_DICTIONARY_LOOKUP;
        String completedQuest = null;

        SharedPreferences.Editor editor = prefs.edit().putInt(KEY_QUEST_LOOKUPS, count);
        if (!claimed && count >= TARGET_QUEST_LOOKUPS) {
            editor.putBoolean(KEY_QUEST_LOOKUPS_CLAIMED, true);
            totalAward += REWARD_QUEST_LOOKUPS;
            completedQuest = "A–Z Word Explorer";
        }
        editor.apply();
        return awardXpInternal(totalAward, completedQuest);
    }

    public synchronized XpAwardResult recordPracticeSessionCompleted(int sessionXp) {
        ensureTodayQuestState();
        int count = prefs.getInt(KEY_QUEST_GAMES, 0) + 1;
        boolean claimed = prefs.getBoolean(KEY_QUEST_GAMES_CLAIMED, false);
        int totalAward = Math.max(0, sessionXp);
        String completedQuest = null;

        SharedPreferences.Editor editor = prefs.edit().putInt(KEY_QUEST_GAMES, count);
        if (!claimed && count >= TARGET_QUEST_GAMES) {
            editor.putBoolean(KEY_QUEST_GAMES_CLAIMED, true);
            totalAward += REWARD_QUEST_GAMES;
            completedQuest = "Daily Arena Challenger";
        }
        editor.apply();
        return awardXpInternal(totalAward, completedQuest);
    }

    private XpAwardResult awardXpInternal(int amount, String questCompletedName) {
        int safeAward = Math.max(0, amount);
        int oldXp = prefs.getInt(KEY_TOTAL_XP, 0);
        int newXp = oldXp + safeAward;
        int oldLevel = calculateLevel(oldXp);
        int newLevel = calculateLevel(newXp);
        prefs.edit().putInt(KEY_TOTAL_XP, newXp).apply();

        return new XpAwardResult(
                safeAward,
                newXp,
                oldLevel,
                newLevel,
                newLevel > oldLevel,
                getRankTitle(newLevel),
                questCompletedName
        );
    }

    private void ensureTodayQuestState() {
        String today = getTodayDateString();
        String savedDate = prefs.getString(KEY_QUEST_DATE, "");
        if (!today.equals(savedDate)) {
            prefs.edit()
                    .putString(KEY_QUEST_DATE, today)
                    .putInt(KEY_QUEST_WORDS, 0)
                    .putInt(KEY_QUEST_LOOKUPS, 0)
                    .putInt(KEY_QUEST_GAMES, 0)
                    .putBoolean(KEY_QUEST_WORDS_CLAIMED, false)
                    .putBoolean(KEY_QUEST_LOOKUPS_CLAIMED, false)
                    .putBoolean(KEY_QUEST_GAMES_CLAIMED, false)
                    .apply();
        }
    }

    private String getTodayDateString() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static int getXpSpanForLevel(int level) {
        int safeLevel = Math.max(1, level);
        return 100 + (safeLevel - 1) * 50;
    }

    public static int getMinXpForLevel(int level) {
        if (level <= 1) {
            return 0;
        }
        int total = 0;
        for (int lvl = 1; lvl < level; lvl++) {
            total += getXpSpanForLevel(lvl);
        }
        return total;
    }

    public static int calculateLevel(int totalXp) {
        int safeXp = Math.max(0, totalXp);
        int level = 1;
        while (safeXp >= getMinXpForLevel(level + 1)) {
            level++;
        }
        return level;
    }

    public static String getRankTitle(int level) {
        if (level <= 1) {
            return "Word Explorer";
        } else if (level == 2) {
            return "Vocab Builder";
        } else if (level == 3) {
            return "Phrase Pathfinder";
        } else if (level == 4) {
            return "Fluent Speaker";
        } else if (level == 5) {
            return "Expression Master";
        }
        return "Word Grandmaster";
    }
}
