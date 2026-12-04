package com.ahsan.fluentpath.data;

import com.ahsan.fluentpath.model.Word;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure Java selection logic that picks a fixed-size daily set of words
 * without repeating words from previously generated days until the full bank is covered.
 */
public final class DailyWordSelector {

    public static final int DAILY_WORD_COUNT = 10;

    public static class SelectionResult {
        private final List<String> selectedIds;
        private final Set<String> updatedUsedIds;

        public SelectionResult(List<String> selectedIds, Set<String> updatedUsedIds) {
            this.selectedIds = selectedIds;
            this.updatedUsedIds = updatedUsedIds;
        }

        public List<String> getSelectedIds() {
            return selectedIds;
        }

        public Set<String> getUpdatedUsedIds() {
            return updatedUsedIds;
        }
    }

    private DailyWordSelector() {
        // Utility class
    }

    public static SelectionResult selectNextDailySet(
            List<Word> allWords,
            Set<String> previouslyUsedIds,
            int count
    ) {
        Set<String> usedIds = previouslyUsedIds == null
                ? new HashSet<>()
                : new HashSet<>(previouslyUsedIds);

        List<String> selected = new ArrayList<>();

        // Step 1: Pick words that have NOT been used in earlier daily sets
        for (Word word : allWords) {
            if (selected.size() >= count) {
                break;
            }
            if (!usedIds.contains(word.getId())) {
                selected.add(word.getId());
            }
        }

        // Step 2: If fewer than `count` unused words remain, start a fresh cycle
        // while avoiding duplicates inside today's own set.
        if (selected.size() < count) {
            usedIds.clear();
            usedIds.addAll(selected);
            for (Word word : allWords) {
                if (selected.size() >= count) {
                    break;
                }
                if (!selected.contains(word.getId())) {
                    selected.add(word.getId());
                }
            }
        }

        usedIds.addAll(selected);
        return new SelectionResult(selected, usedIds);
    }
}
