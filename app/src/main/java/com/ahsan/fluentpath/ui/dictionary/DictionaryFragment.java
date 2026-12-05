package com.ahsan.fluentpath.ui.dictionary;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.data.DictionaryRepository;
import com.ahsan.fluentpath.data.remote.IndianLanguage;
import com.ahsan.fluentpath.game.GameProgressManager;
import com.ahsan.fluentpath.game.LevelUpDialogHelper;
import com.ahsan.fluentpath.model.Word;
import com.ahsan.fluentpath.util.PronunciationHelper;
import com.ahsan.fluentpath.util.UiAnimations;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

/**
 * A–Z Smart Dictionary screen powered by Retrofit (Free Dictionary API + MyMemory Translation API)
 * with Room offline fallback, My Words bookmarking, XP rewards, and inline translations
 * shown directly next to the English word, meaning, and real-life example when requested.
 */
public class DictionaryFragment extends Fragment {

    private DictionaryRepository dictionaryRepository;
    private PronunciationHelper pronunciationHelper;
    private GameProgressManager gameProgressManager;

    private TextInputEditText etSearchWord;
    private TextView tvDictFloatingXp;
    private TextView tvDictStatusBanner;
    private MaterialCardView layoutDictLoading;
    private MaterialCardView layoutDictError;
    private TextView tvDictErrorTitle;
    private TextView tvDictErrorBody;
    private MaterialButton btnDictRetry;
    private MaterialCardView cardDictResult;

    private TextView tvDictWord;
    private TextView tvInlineTranslatedWord;
    private TextView tvDictPronunciation;
    private TextView tvDictPartOfSpeech;
    private ImageButton btnDictBookmark;
    private TextView tvDictMeaning;
    private TextView tvInlineTranslatedMeaning;
    private TextView tvDictExample;
    private TextView tvInlineTranslatedExample;
    private TextView tvDictSynonyms;
    private TextView tvDictAntonyms;

    private MaterialButton btnToggleTranslate;
    private LinearLayout layoutTranslationPanel;
    private ChipGroup chipGroupLanguages;
    private LinearProgressIndicator progressTranslation;
    private LinearLayout layoutTranslationError;
    private TextView tvTranslationError;

    private Word currentWord;
    private String lastSearchedQuery = "";
    private boolean isTranslationVisible = false;
    private IndianLanguage selectedLanguage = IndianLanguage.findByCode("hi");

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_dictionary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dictionaryRepository = new DictionaryRepository(requireContext());
        pronunciationHelper = new PronunciationHelper(requireContext());
        gameProgressManager = new GameProgressManager(requireContext());

        bindViews(view);
        setupListeners(view);

        dictionaryRepository.loadInitialWord(word -> {
            if (!isAdded() || getView() == null || word == null) {
                return;
            }
            if (currentWord == null) {
                showResult(word, false, false);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pronunciationHelper != null) {
            pronunciationHelper.shutdown();
        }
    }

    private void bindViews(View view) {
        etSearchWord = view.findViewById(R.id.etSearchWord);
        tvDictFloatingXp = view.findViewById(R.id.tvDictFloatingXp);
        tvDictStatusBanner = view.findViewById(R.id.tvDictStatusBanner);
        layoutDictLoading = view.findViewById(R.id.layoutDictLoading);
        layoutDictError = view.findViewById(R.id.layoutDictError);
        tvDictErrorTitle = view.findViewById(R.id.tvDictErrorTitle);
        tvDictErrorBody = view.findViewById(R.id.tvDictErrorBody);
        btnDictRetry = view.findViewById(R.id.btnDictRetry);
        cardDictResult = view.findViewById(R.id.cardDictResult);

        tvDictWord = view.findViewById(R.id.tvDictWord);
        tvInlineTranslatedWord = view.findViewById(R.id.tvInlineTranslatedWord);
        tvDictPronunciation = view.findViewById(R.id.tvDictPronunciation);
        tvDictPartOfSpeech = view.findViewById(R.id.tvDictPartOfSpeech);
        btnDictBookmark = view.findViewById(R.id.btnDictBookmark);
        tvDictMeaning = view.findViewById(R.id.tvDictMeaning);
        tvInlineTranslatedMeaning = view.findViewById(R.id.tvInlineTranslatedMeaning);
        tvDictExample = view.findViewById(R.id.tvDictExample);
        tvInlineTranslatedExample = view.findViewById(R.id.tvInlineTranslatedExample);
        tvDictSynonyms = view.findViewById(R.id.tvDictSynonyms);
        tvDictAntonyms = view.findViewById(R.id.tvDictAntonyms);

        btnToggleTranslate = view.findViewById(R.id.btnToggleTranslate);
        layoutTranslationPanel = view.findViewById(R.id.layoutTranslationPanel);
        chipGroupLanguages = view.findViewById(R.id.chipGroupLanguages);
        progressTranslation = view.findViewById(R.id.progressTranslation);
        layoutTranslationError = view.findViewById(R.id.layoutTranslationError);
        tvTranslationError = view.findViewById(R.id.tvTranslationError);
    }

    private void setupListeners(View rootView) {
        MaterialButton btnSearchWord = rootView.findViewById(R.id.btnSearchWord);
        ImageButton btnDictAudio = rootView.findViewById(R.id.btnDictAudio);
        MaterialButton btnRetryTranslation = rootView.findViewById(R.id.btnRetryTranslation);

        Chip chipKite = rootView.findViewById(R.id.chipSampleKite);
        Chip chipResilient = rootView.findViewById(R.id.chipSampleResilient);
        Chip chipSerendipity = rootView.findViewById(R.id.chipSampleSerendipity);
        Chip chipMeticulous = rootView.findViewById(R.id.chipSampleMeticulous);
        Chip chipCandid = rootView.findViewById(R.id.chipSampleCandid);

        chipKite.setOnClickListener(v -> quickSearch("Kite"));
        chipResilient.setOnClickListener(v -> quickSearch("Resilient"));
        chipSerendipity.setOnClickListener(v -> quickSearch("Serendipity"));
        chipMeticulous.setOnClickListener(v -> quickSearch("Meticulous"));
        chipCandid.setOnClickListener(v -> quickSearch("Candid"));

        btnSearchWord.setOnClickListener(v -> handleSearch(rootView));
        etSearchWord.setOnEditorActionListener((textView, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                handleSearch(rootView);
                return true;
            }
            return false;
        });

        btnDictRetry.setOnClickListener(v -> {
            if (!TextUtils.isEmpty(lastSearchedQuery)) {
                performLookup(lastSearchedQuery);
            }
        });

        btnDictAudio.setOnClickListener(v -> {
            UiAnimations.pulsePop(btnDictAudio);
            if (currentWord == null || !pronunciationHelper.speak(currentWord.getWord())) {
                Snackbar.make(rootView, getString(R.string.tts_unavailable_msg), Snackbar.LENGTH_SHORT).show();
            }
        });

        btnDictBookmark.setOnClickListener(v -> {
            if (currentWord == null) {
                return;
            }
            UiAnimations.pulsePop(btnDictBookmark);
            dictionaryRepository.toggleBookmarkForWord(currentWord, updated -> {
                if (!isAdded() || getView() == null || updated == null) {
                    return;
                }
                currentWord = updated;
                updateBookmarkButton();
                Snackbar.make(
                        rootView,
                        getString(
                                updated.isBookmarked()
                                        ? R.string.dict_saved_to_vault
                                        : R.string.dict_removed_from_vault,
                                updated.getWord()
                        ),
                        Snackbar.LENGTH_SHORT
                ).show();
            });
        });

        btnToggleTranslate.setOnClickListener(v -> {
            isTranslationVisible = !isTranslationVisible;
            updateTranslationPanelVisibility();
            if (isTranslationVisible && currentWord != null) {
                fetchSelectedLanguageTranslation();
            } else {
                resetInlineTranslationOutputs();
            }
        });

        chipGroupLanguages.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            selectedLanguage = languageFromChipId(checkedIds.get(0));
            if (isTranslationVisible && currentWord != null) {
                fetchSelectedLanguageTranslation();
            }
        });

        btnRetryTranslation.setOnClickListener(v -> {
            if (currentWord != null) {
                fetchSelectedLanguageTranslation();
            }
        });
    }

    private void quickSearch(String wordName) {
        etSearchWord.setText(wordName);
        etSearchWord.setSelection(wordName.length());
        performLookup(wordName);
    }

    private void handleSearch(View rootView) {
        String query = etSearchWord.getText() == null ? "" : etSearchWord.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            Snackbar.make(rootView, getString(R.string.dict_empty_query_msg), Snackbar.LENGTH_SHORT).show();
            return;
        }
        performLookup(query);
    }

    private void performLookup(String query) {
        lastSearchedQuery = query;
        showLoadingState();

        dictionaryRepository.lookupWord(query, new DictionaryRepository.LookupCallback() {
            @Override
            public void onSuccess(Word word, boolean isOfflineFallback) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                showResult(word, isOfflineFallback, true);
            }

            @Override
            public void onNotFound(String cleanQuery) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                showErrorState(
                        getString(R.string.dict_not_found_title),
                        getString(R.string.dict_not_found_body, cleanQuery),
                        false
                );
            }

            @Override
            public void onError(String message) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                showErrorState(getString(R.string.dict_error_title), message, true);
            }
        });
    }

    private void showLoadingState() {
        layoutDictLoading.setVisibility(View.VISIBLE);
        layoutDictError.setVisibility(View.GONE);
        cardDictResult.setVisibility(View.GONE);
    }

    private void showErrorState(String title, String body, boolean showRetry) {
        layoutDictLoading.setVisibility(View.GONE);
        cardDictResult.setVisibility(View.GONE);
        layoutDictError.setVisibility(View.VISIBLE);

        tvDictErrorTitle.setText(title);
        tvDictErrorBody.setText(body);
        btnDictRetry.setVisibility(showRetry ? View.VISIBLE : View.GONE);
        UiAnimations.shakeError(layoutDictError);
    }

    private void showResult(Word word, boolean isOfflineFallback, boolean awardSearchXp) {
        currentWord = word;
        layoutDictLoading.setVisibility(View.GONE);
        layoutDictError.setVisibility(View.GONE);
        cardDictResult.setVisibility(View.VISIBLE);

        tvDictStatusBanner.setText(isOfflineFallback
                ? R.string.dict_offline_notice
                : R.string.dict_live_notice);

        tvDictWord.setText(word.getWord());
        tvDictPronunciation.setText(word.getPronunciation());
        tvDictPartOfSpeech.setText(word.getPartOfSpeech());
        tvDictMeaning.setText(word.getMeaning());

        if (TextUtils.isEmpty(word.getExample())) {
            tvDictExample.setText(R.string.dict_no_example);
        } else {
            tvDictExample.setText(getString(R.string.word_example_quoted, word.getExample()));
        }

        tvDictSynonyms.setText(word.getSynonyms());
        tvDictAntonyms.setText(word.getAntonyms());
        updateBookmarkButton();

        isTranslationVisible = false;
        updateTranslationPanelVisibility();
        resetInlineTranslationOutputs();
        UiAnimations.animateCardEntrance(cardDictResult, 0);

        if (awardSearchXp && getContext() != null) {
            GameProgressManager.XpAwardResult result = gameProgressManager.recordDictionaryLookup();
            UiAnimations.showFloatingXpToast(
                    tvDictFloatingXp,
                    getString(R.string.game_xp_earned_toast, result.getAwardedXp())
            );
            if (result.getQuestCompletedName() != null && getView() != null) {
                Snackbar.make(
                        getView(),
                        getString(
                                R.string.game_quest_completed_toast,
                                result.getQuestCompletedName(),
                                GameProgressManager.REWARD_QUEST_LOOKUPS
                        ),
                        Snackbar.LENGTH_SHORT
                ).show();
            }
            LevelUpDialogHelper.showIfLeveledUp(requireContext(), result);
        }
    }

    private void updateBookmarkButton() {
        if (!isAdded() || currentWord == null || btnDictBookmark == null) {
            return;
        }
        boolean bookmarked = currentWord.isBookmarked();
        btnDictBookmark.setImageResource(
                bookmarked ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline
        );
        btnDictBookmark.setColorFilter(ContextCompat.getColor(
                requireContext(),
                bookmarked ? R.color.fluent_teal : R.color.fluent_navy
        ));
    }

    private void updateTranslationPanelVisibility() {
        layoutTranslationPanel.setVisibility(isTranslationVisible ? View.VISIBLE : View.GONE);
        if (isTranslationVisible) {
            UiAnimations.animateCardEntrance(layoutTranslationPanel, 0);
        }
        btnToggleTranslate.setText(
                isTranslationVisible ? R.string.dict_translate_hide : R.string.dict_translate_show
        );
    }

    private void resetInlineTranslationOutputs() {
        progressTranslation.setVisibility(View.GONE);
        layoutTranslationError.setVisibility(View.GONE);
        tvInlineTranslatedWord.setVisibility(View.GONE);
        tvInlineTranslatedMeaning.setVisibility(View.GONE);
        tvInlineTranslatedExample.setVisibility(View.GONE);
    }

    private void fetchSelectedLanguageTranslation() {
        if (currentWord == null) {
            return;
        }
        final String requestedWord = currentWord.getWord();
        final String requestedCode = selectedLanguage.getCode();

        progressTranslation.setVisibility(View.VISIBLE);
        layoutTranslationError.setVisibility(View.GONE);
        tvInlineTranslatedWord.setVisibility(View.GONE);
        tvInlineTranslatedMeaning.setVisibility(View.GONE);
        tvInlineTranslatedExample.setVisibility(View.GONE);

        dictionaryRepository.translateOnDemand(
                currentWord.getWord(),
                currentWord.getMeaning(),
                currentWord.getExample(),
                selectedLanguage,
                new DictionaryRepository.TranslationCallback() {
                    @Override
                    public void onSuccess(DictionaryRepository.TranslationResult result) {
                        if (!isAdded() || getView() == null || currentWord == null) {
                            return;
                        }
                        if (!requestedWord.equals(currentWord.getWord())
                                || !requestedCode.equals(selectedLanguage.getCode())) {
                            return;
                        }
                        progressTranslation.setVisibility(View.GONE);
                        layoutTranslationError.setVisibility(View.GONE);

                        String langName = result.getLanguage().getEnglishName();

                        // Show translated word right next to English word
                        tvInlineTranslatedWord.setVisibility(View.VISIBLE);
                        tvInlineTranslatedWord.setText(getString(
                                R.string.dict_translate_word_inline,
                                langName,
                                result.getTranslatedWord()
                        ));
                        UiAnimations.pulsePop(tvInlineTranslatedWord);

                        // Show translated meaning right below English meaning
                        if (!TextUtils.isEmpty(result.getTranslatedMeaning())) {
                            tvInlineTranslatedMeaning.setVisibility(View.VISIBLE);
                            tvInlineTranslatedMeaning.setText(getString(
                                    R.string.dict_translate_meaning_prefix,
                                    langName,
                                    result.getTranslatedMeaning()
                            ));
                            UiAnimations.animateCardEntrance(tvInlineTranslatedMeaning, 0);
                        } else {
                            tvInlineTranslatedMeaning.setVisibility(View.GONE);
                        }

                        // Show translated real-life example right below English example
                        if (!TextUtils.isEmpty(result.getTranslatedExample())) {
                            tvInlineTranslatedExample.setVisibility(View.VISIBLE);
                            tvInlineTranslatedExample.setText(getString(
                                    R.string.dict_translate_example_prefix,
                                    langName,
                                    result.getTranslatedExample()
                            ));
                            UiAnimations.animateCardEntrance(tvInlineTranslatedExample, 1);
                        } else {
                            tvInlineTranslatedExample.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(String message) {
                        if (!isAdded() || getView() == null || currentWord == null) {
                            return;
                        }
                        if (!requestedWord.equals(currentWord.getWord())
                                || !requestedCode.equals(selectedLanguage.getCode())) {
                            return;
                        }
                        progressTranslation.setVisibility(View.GONE);
                        layoutTranslationError.setVisibility(View.VISIBLE);
                        tvTranslationError.setText(message);
                    }
                }
        );
    }

    private IndianLanguage languageFromChipId(int chipId) {
        if (chipId == R.id.chipLangGu) {
            return IndianLanguage.findByCode("gu");
        } else if (chipId == R.id.chipLangKn) {
            return IndianLanguage.findByCode("kn");
        } else if (chipId == R.id.chipLangMr) {
            return IndianLanguage.findByCode("mr");
        } else if (chipId == R.id.chipLangBn) {
            return IndianLanguage.findByCode("bn");
        } else if (chipId == R.id.chipLangTa) {
            return IndianLanguage.findByCode("ta");
        } else if (chipId == R.id.chipLangTe) {
            return IndianLanguage.findByCode("te");
        } else if (chipId == R.id.chipLangMl) {
            return IndianLanguage.findByCode("ml");
        } else if (chipId == R.id.chipLangPa) {
            return IndianLanguage.findByCode("pa");
        } else if (chipId == R.id.chipLangUr) {
            return IndianLanguage.findByCode("ur");
        } else if (chipId == R.id.chipLangOr) {
            return IndianLanguage.findByCode("or");
        } else if (chipId == R.id.chipLangAs) {
            return IndianLanguage.findByCode("as");
        }
        return IndianLanguage.findByCode("hi");
    }
}
