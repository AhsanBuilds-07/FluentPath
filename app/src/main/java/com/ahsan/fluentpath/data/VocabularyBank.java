package com.ahsan.fluentpath.data;

import com.ahsan.fluentpath.model.Word;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Curated bank of intermediate everyday English words used for daily vocabulary generation.
 * In Phase 3, this initial catalog will seed the local Room database.
 */
public final class VocabularyBank {

    private static final List<Word> ALL_WORDS = new ArrayList<>();
    private static final Map<String, Word> WORD_BY_ID = new LinkedHashMap<>();

    static {
        addWord("w01", "Resilient", "/rɪˈzɪliənt/", "Adjective",
                "Able to recover quickly from difficult situations or setbacks.",
                "She remained resilient even after missing the first project deadline.",
                "adaptable, strong, flexible",
                "fragile, rigid, vulnerable",
                "resilient mindset, emotionally resilient, resilient community");

        addWord("w02", "Pragmatic", "/præɡˈmætɪk/", "Adjective",
                "Dealing with problems in a practical and realistic way rather than only in theory.",
                "Let us take a pragmatic approach so we can finish the release on time.",
                "practical, realistic, sensible",
                "idealistic, impractical",
                "pragmatic approach, pragmatic solution, pragmatic decision");

        addWord("w03", "Eloquent", "/ˈeləkwənt/", "Adjective",
                "Able to express ideas clearly, fluently, and persuasively in speech or writing.",
                "He gave an eloquent presentation that answered every client question.",
                "articulate, expressive, fluent",
                "hesitant, unclear, inarticulate",
                "eloquent speaker, eloquent speech, eloquent argument");

        addWord("w04", "Substantial", "/səbˈstænʃəl/", "Adjective",
                "Large in amount, value, or importance.",
                "Daily reading leads to a substantial improvement in your vocabulary.",
                "significant, considerable, sizable",
                "minor, slight, negligible",
                "substantial progress, substantial amount, substantial difference");

        addWord("w05", "Meticulous", "/məˈtɪkjələs/", "Adjective",
                "Showing great attention to small details and being very careful.",
                "She kept meticulous notes before every university exam.",
                "careful, thorough, precise",
                "careless, sloppy, hasty",
                "meticulous planning, meticulous attention, meticulous research");

        addWord("w06", "Candid", "/ˈkændɪd/", "Adjective",
                "Honest and direct in what you say, without hiding your true thoughts.",
                "I appreciate your candid feedback on my resume.",
                "honest, frank, straightforward",
                "guarded, evasive, secretive",
                "candid feedback, candid conversation, to be candid");

        addWord("w07", "Consistent", "/kənˈsɪstənt/", "Adjective",
                "Acting or performing in the same reliable way over time.",
                "Consistent daily practice matters more than studying once a week.",
                "steady, reliable, regular",
                "inconsistent, erratic, unpredictable",
                "consistent effort, consistent results, stay consistent");

        addWord("w08", "Adaptable", "/əˈdæptəbl/", "Adjective",
                "Able to adjust easily to new conditions, tools, or environments.",
                "Being adaptable helps you feel confident when joining a new team.",
                "flexible, versatile, adjustable",
                "inflexible, stubborn, rigid",
                "highly adaptable, adaptable skills, adaptable to change");

        addWord("w09", "Concise", "/kənˈsaɪs/", "Adjective",
                "Giving a lot of clear information in just a few words.",
                "Please write a concise summary at the top of your email.",
                "brief, crisp, succinct",
                "wordy, lengthy, rambling",
                "clear and concise, concise summary, concise answer");

        addWord("w10", "Clarify", "/ˈklærəfaɪ/", "Verb",
                "To make an idea or statement easier to understand by explaining it clearly.",
                "Could you clarify what you meant by the last requirement?",
                "explain, simplify, illuminate",
                "confuse, obscure, complicate",
                "clarify a point, clarify expectations, let me clarify");

        addWord("w11", "Versatile", "/ˈvɜːrsətaɪl/", "Adjective",
                "Able to do many different things or be used in many ways.",
                "She is a versatile developer who is comfortable with both UI and backend logic.",
                "adaptable, multipurpose, capable",
                "limited, specialized, inflexible",
                "versatile skill, versatile tool, versatile player");

        addWord("w12", "Plausible", "/ˈplɔːzəbl/", "Adjective",
                "Seeming reasonable, believable, or likely to be true.",
                "He gave a plausible explanation for why the bus arrived late.",
                "believable, credible, reasonable",
                "implausible, unlikely, unbelievable",
                "plausible excuse, plausible explanation, sound plausible");

        addWord("w13", "Diligent", "/ˈdɪlɪdʒənt/", "Adjective",
                "Showing steady, careful effort in your work or studies.",
                "Her diligent preparation helped her pass the technical interview smoothly.",
                "hardworking, dedicated, thorough",
                "lazy, careless, negligent",
                "diligent student, diligent effort, be diligent about");

        addWord("w14", "Inevitable", "/ɪnˈevɪtəbl/", "Adjective",
                "Certain to happen and impossible to avoid.",
                "Making small mistakes is inevitable when you start speaking a new language.",
                "unavoidable, certain, bound to happen",
                "avoidable, preventable, uncertain",
                "inevitable outcome, almost inevitable, accept the inevitable");

        addWord("w15", "Empathy", "/ˈempəθi/", "Noun",
                "The ability to understand and share how another person feels.",
                "Good customer support starts with listening with patience and empathy.",
                "compassion, understanding, sensitivity",
                "indifference, apathy, coldness",
                "show empathy, feel empathy for, speak with empathy");

        addWord("w16", "Proficient", "/prəˈfɪʃənt/", "Adjective",
                "Skilled and confident at doing something because of practice.",
                "After six months of practice, he became proficient in spoken English.",
                "skilled, capable, competent",
                "inexperienced, unskilled, clumsy",
                "proficient in, highly proficient, become proficient");

        addWord("w17", "Tactful", "/ˈtæktfəl/", "Adjective",
                "Careful not to upset or offend someone when giving difficult news or feedback.",
                "She found a tactful way to point out the mistake during the meeting.",
                "diplomatic, polite, considerate",
                "tactless, blunt, insensitive",
                "tactful reminder, tactful response, be tactful");

        addWord("w18", "Prioritize", "/praɪˈɒrətaɪz/", "Verb",
                "To decide which tasks are most important and handle them first.",
                "I need to prioritize revising yesterday's words before starting a new topic.",
                "rank, focus on, put first",
                "neglect, postpone, ignore",
                "prioritize tasks, prioritize health, learn to prioritize");

        addWord("w19", "Ambiguous", "/æmˈbɪɡjuəs/", "Adjective",
                "Having more than one possible meaning and therefore unclear.",
                "The instructions were ambiguous, so everyone interpreted them differently.",
                "unclear, vague, uncertain",
                "clear, explicit, definite",
                "ambiguous statement, remain ambiguous, avoid ambiguous wording");

        addWord("w20", "Initiative", "/ɪˈnɪʃətɪv/", "Noun",
                "The ability to take action on your own without waiting to be told.",
                "Taking the initiative to ask questions makes you learn twice as fast.",
                "drive, enterprise, self-motivation",
                "hesitation, passivity, inaction",
                "take the initiative, show initiative, on your own initiative");

        addWord("w21", "Collaborative", "/kəˈlæbərətɪv/", "Adjective",
                "Involving two or more people working together toward a shared goal.",
                "A collaborative study group keeps everyone motivated.",
                "cooperative, team-oriented, joint",
                "competitive, isolated, uncooperative",
                "collaborative effort, collaborative environment, collaborative spirit");

        addWord("w22", "Sustainable", "/səˈsteɪnəbl/", "Adjective",
                "Able to continue steadily over a long period without burning out or running out.",
                "Learning ten words a day is a sustainable habit you can keep all year.",
                "maintainable, lasting, viable",
                "unsustainable, temporary, short-lived",
                "sustainable habit, sustainable pace, long-term sustainable");

        addWord("w23", "Articulate", "/ɑːrˈtɪkjələt/", "Adjective",
                "Able to express thoughts and feelings clearly and effectively.",
                "Writing down your thoughts daily helps you become more articulate.",
                "fluent, well-spoken, clear",
                "inarticulate, hesitant, mumbling",
                "articulate speaker, articulate ideas clearly, well-articulate");

        addWord("w24", "Composure", "/kəmˈpoʊʒər/", "Noun",
                "The state of being calm and in control of your emotions.",
                "Even when the question was unexpected, she kept her composure.",
                "calmness, poise, self-control",
                "panic, agitation, nervousness",
                "keep your composure, lose composure, regain composure");

        addWord("w25", "Nuance", "/ˈnjuːɑːns/", "Noun",
                "A small, subtle difference in meaning, tone, or expression.",
                "Reading stories helps you notice the nuance between similar English words.",
                "subtlety, shade, distinction",
                "obviousness, bluntness",
                "subtle nuance, capture the nuance, understand the nuances");

        addWord("w26", "Leverage", "/ˈlevərɪdʒ/", "Verb",
                "To use something you already have in order to achieve a better result.",
                "You can leverage your Java knowledge to build real Android apps faster.",
                "utilize, capitalize on, use effectively",
                "waste, neglect, misuse",
                "leverage skills, leverage experience, leverage an opportunity");

        addWord("w27", "Constructive", "/kənˈstrʌktɪv/", "Adjective",
                "Helpful and intended to improve something rather than just criticize.",
                "The mentor gave constructive suggestions to make the layout cleaner.",
                "helpful, productive, supportive",
                "destructive, unhelpful, negative",
                "constructive feedback, constructive criticism, constructive discussion");

        addWord("w28", "Spontaneous", "/spɒnˈteɪniəs/", "Adjective",
                "Happening naturally without being planned or rehearsed in advance.",
                "Daily speaking practice makes your replies feel more spontaneous.",
                "natural, unplanned, impulsive",
                "rehearsed, scripted, planned",
                "spontaneous reply, spontaneous decision, sound spontaneous");

        addWord("w29", "Perspective", "/pərˈspektɪv/", "Noun",
                "A particular attitude toward or way of looking at something.",
                "Talking with people from different backgrounds gives you a fresh perspective.",
                "viewpoint, outlook, angle",
                "bias, narrow-mindedness",
                "fresh perspective, from my perspective, put things in perspective");

        addWord("w30", "Momentum", "/moʊˈmentəm/", "Noun",
                "The strength or speed of progress that keeps something moving forward.",
                "Completing one phase at a time builds real momentum on your project.",
                "drive, progress, energy",
                "stagnation, standstill, slowdown",
                "build momentum, keep the momentum going, gain momentum");
    }

    private VocabularyBank() {
        // Utility class
    }

    private static void addWord(
            String id,
            String word,
            String pronunciation,
            String partOfSpeech,
            String meaning,
            String example,
            String synonyms,
            String antonyms,
            String commonPhrases
    ) {
        Word entry = new Word(
                id,
                word,
                pronunciation,
                partOfSpeech,
                meaning,
                example,
                synonyms,
                antonyms,
                commonPhrases
        );
        ALL_WORDS.add(entry);
        WORD_BY_ID.put(id, entry);
    }

    public static List<Word> getAllWords() {
        List<Word> copies = new ArrayList<>(ALL_WORDS.size());
        for (Word word : ALL_WORDS) {
            copies.add(word.copy());
        }
        return copies;
    }

    public static Word findById(String id) {
        Word found = WORD_BY_ID.get(id);
        return found == null ? null : found.copy();
    }
}
