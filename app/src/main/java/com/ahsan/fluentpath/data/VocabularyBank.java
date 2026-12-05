package com.ahsan.fluentpath.data;

import com.ahsan.fluentpath.model.Word;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Curated bank of 120 everyday & intermediate A–Z English words (12 days of non-repeating daily words)
 * stored locally in Room, complemented by live A–Z dictionary lookups via API.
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

        addWord("w31", "Anchor", "/ˈæŋkər/", "Noun",
                "A heavy object or reliable habit that keeps something steady and secure.",
                "Morning reading became an anchor that kept my whole day calm.",
                "support, mainstay, stabilizer",
                "distraction, instability",
                "drop anchor, emotional anchor, steady anchor");

        addWord("w32", "Aspire", "/əˈspaɪər/", "Verb",
                "To have a strong desire or ambition to achieve something meaningful.",
                "Many young learners aspire to speak English confidently at work.",
                "aim, strive, hope",
                "settle, neglect",
                "aspire to be, aspire toward, aspire to greatness");

        addWord("w33", "Authentic", "/ɔːˈθentɪk/", "Adjective",
                "Real, genuine, and true to yourself rather than copied or fake.",
                "Speaking in your own authentic voice makes people trust you quickly.",
                "genuine, real, sincere",
                "fake, artificial, insincere",
                "authentic voice, authentic experience, stay authentic");

        addWord("w34", "Balance", "/ˈbæləns/", "Noun",
                "A healthy state where different parts of life or work receive the right attention.",
                "Finding a balance between study and rest helps your memory stay sharp.",
                "harmony, stability, equilibrium",
                "imbalance, chaos, excess",
                "work-life balance, strike a balance, keep balance");

        addWord("w35", "Beacon", "/ˈbiːkən/", "Noun",
                "A bright light or inspiring example that guides people in the right direction.",
                "Her positive attitude served as a beacon of hope for the whole class.",
                "guide, signal, inspiration",
                "obstacle, shadow",
                "beacon of hope, shining beacon, act as a beacon");

        addWord("w36", "Benevolent", "/bəˈnevələnt/", "Adjective",
                "Kind, generous, and genuinely wanting to help other people.",
                "The benevolent teacher stayed after class to help every struggling student.",
                "kind, generous, caring",
                "cruel, selfish, harsh",
                "benevolent act, benevolent leader, benevolent smile");

        addWord("w37", "Blueprint", "/ˈbluːprɪnt/", "Noun",
                "A detailed plan or guide showing how to build or achieve something.",
                "Writing down daily goals gave us a clear blueprint for the whole month.",
                "plan, design, roadmap",
                "guesswork, confusion",
                "detailed blueprint, follow a blueprint, blueprint for success");

        addWord("w38", "Breeze", "/briːz/", "Noun",
                "A gentle, pleasant wind; also something very easy to do.",
                "A cool evening breeze made walking through the park refreshing.",
                "gust, zephyr, wind",
                "storm, gale, tempest",
                "cool breeze, gentle breeze, a breeze to finish");

        addWord("w39", "Bridge", "/brɪdʒ/", "Verb",
                "To connect two different things or reduce the gap between people.",
                "Learning a common language helps bridge cultures across the world.",
                "connect, link, unite",
                "divide, separate, split",
                "bridge the gap, bridge differences, build a bridge");

        addWord("w40", "Brighten", "/ˈbraɪtən/", "Verb",
                "To make a room, mood, or situation feel happier and more hopeful.",
                "One kind message from a friend can brighten an entire stressful afternoon.",
                "cheer, uplift, illuminate",
                "darken, dampen, sadden",
                "brighten your day, brighten the mood, brighten up");

        addWord("w41", "Calm", "/kɑːm/", "Adjective",
                "Peaceful, relaxed, and free from panic or strong worry.",
                "Staying calm during an interview helps you remember every good example.",
                "peaceful, composed, steady",
                "anxious, frantic, nervous",
                "stay calm, calm voice, calm atmosphere");

        addWord("w42", "Cascade", "/kæˈskeɪd/", "Noun",
                "A small waterfall, or a quick series of things happening one after another.",
                "One small victory triggered a cascade of confidence for the rest of the week.",
                "waterfall, stream, series",
                "trickle, drought",
                "cascade of ideas, water cascade, cascade effect");

        addWord("w43", "Catalyst", "/ˈkætəlɪst/", "Noun",
                "A person or event that causes an important change to happen faster.",
                "Joining a daily reading club was the catalyst for her fluent speaking.",
                "spark, trigger, motivator",
                "barrier, deterrent, brake",
                "act as a catalyst, catalyst for change, growth catalyst");

        addWord("w44", "Cherish", "/ˈtʃerɪʃ/", "Verb",
                "To care deeply for someone or something and hold it close to your heart.",
                "I cherish the quiet morning minutes spent learning new English phrases.",
                "treasure, value, appreciate",
                "neglect, disregard, abandon",
                "cherish memories, cherish family, cherish the moment");

        addWord("w45", "Compass", "/ˈkʌmpəs/", "Noun",
                "An instrument showing direction, or inner values that guide your choices.",
                "Your personal values act like a compass when you face tough decisions.",
                "guide, direction, navigator",
                "aimlessness, confusion",
                "moral compass, pocket compass, lose your compass");

        addWord("w46", "Confidence", "/ˈkɒnfɪdəns/", "Noun",
                "A quiet belief in your own ability to handle tasks and speak clearly.",
                "Practicing five minutes every morning builds real confidence over time.",
                "self-assurance, belief, poise",
                "doubt, fear, hesitation",
                "build confidence, speak with confidence, boost confidence");

        addWord("w47", "Courage", "/ˈkɜːrɪdʒ/", "Noun",
                "The strength to face fear, difficulty, or speaking up even when nervous.",
                "It takes courage to speak a new language in front of a group.",
                "bravery, boldness, grit",
                "fear, cowardice, timidity",
                "take courage, find the courage, show courage");

        addWord("w48", "Craft", "/krɑːft/", "Verb",
                "To make or write something carefully with skill and thought.",
                "Take time to craft a polite, clear reply before sending your email.",
                "shape, design, create",
                "rush, ruin, destroy",
                "craft a message, craft a story, master your craft");

        addWord("w49", "Curiosity", "/ˌkjʊriˈɒsəti/", "Noun",
                "A strong desire to learn, explore, and ask questions about how things work.",
                "Curiosity turns daily vocabulary practice from a chore into an adventure.",
                "wonder, interest, inquisitiveness",
                "boredom, apathy, indifference",
                "spark curiosity, natural curiosity, out of curiosity");

        addWord("w50", "Dazzle", "/ˈdæzəl/", "Verb",
                "To impress or amaze someone strongly with skill, beauty, or bright light.",
                "Clear storytelling can dazzle listeners much more than complicated words.",
                "amaze, impress, shine",
                "bore, disappoint, dull",
                "dazzle the audience, dazzle with skill, dazzling smile");

        addWord("w51", "Dedication", "/ˌdedɪˈkeɪʃən/", "Noun",
                "Full commitment and steady hard work toward something you care about.",
                "With daily dedication, even complex grammar rules start feeling natural.",
                "commitment, devotion, loyalty",
                "laziness, neglect, apathy",
                "show dedication, pure dedication, dedication to learning");

        addWord("w52", "Delight", "/dɪˈlaɪt/", "Noun",
                "A feeling of great pleasure, joy, and happy surprise.",
                "She smiled with delight when she understood the entire English movie.",
                "joy, pleasure, happiness",
                "sorrow, disappointment, gloom",
                "pure delight, take delight in, to my delight");

        addWord("w53", "Discover", "/dɪˈskʌvər/", "Verb",
                "To find something new, learn an unexpected fact, or uncover hidden talent.",
                "Every time you open the dictionary, you discover useful words for real life.",
                "find, uncover, explore",
                "miss, overlook, hide",
                "discover new words, discover a talent, ready to discover");

        addWord("w54", "Dynamic", "/daɪˈnæmɪk/", "Adjective",
                "Full of energy, movement, and fresh ideas that keep growing.",
                "A dynamic speaker keeps the audience curious from the first sentence.",
                "energetic, lively, active",
                "static, dull, sluggish",
                "dynamic speaker, dynamic team, dynamic approach");

        addWord("w55", "Echo", "/ˈekoʊ/", "Verb",
                "To repeat a sound, or to repeat and support someone else's idea.",
                "Many team members chose to echo her thoughtful suggestion during the call.",
                "repeat, reflect, mirror",
                "contradict, silence, ignore",
                "echo a sentiment, echo across, echo the idea");

        addWord("w56", "Elevate", "/ˈelɪveɪt/", "Verb",
                "To lift something higher or improve the quality of your work or speech.",
                "Using accurate verbs can instantly elevate your everyday conversation.",
                "lift, raise, upgrade",
                "lower, drop, worsen",
                "elevate your skills, elevate the mood, elevate quality");

        addWord("w57", "Embrace", "/ɪmˈbreɪs/", "Verb",
                "To accept a new challenge, idea, or opportunity willingly and warmly.",
                "When you embrace small mistakes, you learn English twice as fast.",
                "welcome, accept, adopt",
                "reject, avoid, resist",
                "embrace change, embrace challenges, warm embrace");

        addWord("w58", "Endeavor", "/ɪnˈdevər/", "Noun",
                "A serious, hopeful effort to achieve something worthwhile.",
                "Building a strong vocabulary is a rewarding lifelong endeavor.",
                "effort, attempt, pursuit",
                "idleness, surrender",
                "creative endeavor, worthwhile endeavor, make every endeavor");

        addWord("w59", "Enhance", "/ɪnˈhæns/", "Verb",
                "To improve the quality, value, or clarity of something.",
                "Adding real-life examples will enhance how well you remember new words.",
                "improve, boost, enrich",
                "weaken, reduce, spoil",
                "enhance learning, enhance clarity, enhance your profile");

        addWord("w60", "Enthusiasm", "/ɪnˈθjuːziæzəm/", "Noun",
                "Warm excitement and eager energy for doing or learning something.",
                "Her enthusiasm for reading inspired her younger brother to join in.",
                "excitement, passion, eagerness",
                "boredom, indifference, gloom",
                "full of enthusiasm, show enthusiasm, share enthusiasm");

        addWord("w61", "Explore", "/ɪkˈsplɔːr/", "Verb",
                "To look around, examine a topic closely, or travel to learn more.",
                "Tap any unfamiliar word to explore its meaning, audio, and examples.",
                "investigate, examine, travel",
                "ignore, overlook",
                "explore ideas, explore the world, explore options");

        addWord("w62", "Flourish", "/ˈflɜːrɪʃ/", "Verb",
                "To grow strongly, succeed, and stay healthy in a supportive environment.",
                "Good habits flourish when you celebrate small daily progress.",
                "thrive, bloom, prosper",
                "wither, decline, struggle",
                "flourish at work, help ideas flourish, begin to flourish");

        addWord("w63", "Focus", "/ˈfoʊkəs/", "Noun",
                "Clear, steady attention directed toward one important task at a time.",
                "Ten minutes of pure focus beats an hour of distracted scrolling.",
                "concentration, attention, clarity",
                "distraction, scatter, confusion",
                "stay in focus, sharp focus, lose focus");

        addWord("w64", "Foresight", "/ˈfɔːrsaɪt/", "Noun",
                "The wise ability to imagine what might happen next and prepare early.",
                "Setting a reminder in the evening shows great foresight for tomorrow.",
                "vision, planning, prudence",
                "shortsightedness, carelessness",
                "have the foresight, wise foresight, lack foresight");

        addWord("w65", "Foster", "/ˈfɒstər/", "Verb",
                "To encourage something good—like trust, learning, or teamwork—to grow.",
                "Friendly discussions foster confidence among beginner English speakers.",
                "encourage, nurture, promote",
                "discourage, hinder, block",
                "foster growth, foster teamwork, foster curiosity");

        addWord("w66", "Genuine", "/ˈdʒenjuɪn/", "Adjective",
                "Honest, real, and coming from true feelings rather than pretending.",
                "A genuine compliment always makes a conversation feel warmer.",
                "authentic, sincere, true",
                "fake, false, pretend",
                "genuine interest, genuine smile, genuine effort");

        addWord("w67", "Glimpse", "/ɡlɪmps/", "Noun",
                "A quick, brief look at something or an early sign of a bigger picture.",
                "Looking out the train window gave us a glimpse of the sunrise.",
                "peek, glance, flash",
                "stare, full view",
                "catch a glimpse, brief glimpse, glimpse of the future");

        addWord("w68", "Graceful", "/ˈɡreɪsfəl/", "Adjective",
                "Moving or behaving in a smooth, polite, and respectful way.",
                "She gave a graceful reply even when the question caught her off guard.",
                "elegant, polite, smooth",
                "clumsy, awkward, rude",
                "graceful manner, graceful movement, graceful response");

        addWord("w69", "Gratitude", "/ˈɡrætɪtjuːd/", "Noun",
                "A warm feeling of thankfulness for kindness, help, or good moments.",
                "Expressing gratitude to your mentors strengthens lasting relationships.",
                "thankfulness, appreciation",
                "ingratitude, resentment",
                "show gratitude, deep gratitude, gratitude journal");

        addWord("w70", "Harmony", "/ˈhɑːrməni/", "Noun",
                "A peaceful agreement where people or parts work together smoothly.",
                "Neighbors lived in harmony and helped each other during festivals.",
                "peace, unity, agreement",
                "conflict, discord, clash",
                "live in harmony, work in harmony, perfect harmony");

        addWord("w71", "Heritage", "/ˈherɪtɪdʒ/", "Noun",
                "Traditions, languages, and values passed down from earlier generations.",
                "Translating English words into your mother tongue honors your heritage.",
                "tradition, legacy, culture",
                "novelty, forgetting",
                "cultural heritage, rich heritage, protect heritage");

        addWord("w72", "Horizon", "/həˈraɪzən/", "Noun",
                "The distant line where the earth meets the sky, or future possibilities ahead.",
                "Learning a global language opens an exciting new horizon for your career.",
                "skyline, outlook, future",
                "limit, boundary",
                "on the horizon, broaden your horizon, beyond the horizon");

        addWord("w73", "Humble", "/ˈhʌmbəl/", "Adjective",
                "Modest and respectful, without bragging about your own achievements.",
                "Even top leaders stay humble and keep learning from everyone around them.",
                "modest, respectful, down-to-earth",
                "arrogant, boastful, proud",
                "stay humble, humble beginning, humble attitude");

        addWord("w74", "Illuminate", "/ɪˈluːmɪneɪt/", "Verb",
                "To light up a dark space or make a confusing subject easy to see.",
                "Simple real-life examples illuminate what a tricky word actually means.",
                "brighten, clarify, explain",
                "darken, confuse, hide",
                "illuminate the room, illuminate a point, warmly illuminate");

        addWord("w75", "Imagine", "/ɪˈmædʒɪn/", "Verb",
                "To form a vivid picture or creative idea inside your mind.",
                "Imagine how confident you will feel after mastering one hundred new words.",
                "picture, envision, dream",
                "ignore, doubt",
                "imagine a world, hard to imagine, imagine yourself");

        addWord("w76", "Impact", "/ˈɪmpækt/", "Noun",
                "A strong effect or meaningful difference made on a person or situation.",
                "Even ten minutes of daily reading has a lasting impact on fluency.",
                "effect, influence, impression",
                "insignificance, weakness",
                "positive impact, make an impact, lasting impact");

        addWord("w77", "Inspire", "/ɪnˈspaɪər/", "Verb",
                "To fill someone with fresh motivation, creativity, and courage to act.",
                "Great teachers inspire students to believe in their own potential.",
                "motivate, encourage, uplift",
                "discourage, dampen, bore",
                "inspire others, inspire confidence, deeply inspire");

        addWord("w78", "Integrity", "/ɪnˈteɡrəti/", "Noun",
                "The quality of being honest and doing the right thing even when nobody watches.",
                "People trust colleagues who speak and work with integrity every day.",
                "honesty, character, honor",
                "dishonesty, deceit, corruption",
                "act with integrity, personal integrity, high integrity");

        addWord("w79", "Journey", "/ˈdʒɜːrni/", "Noun",
                "The act of traveling from one place to another, or long-term personal growth.",
                "Your English fluency journey becomes fun when each step feels like a game.",
                "voyage, path, adventure",
                "standstill, halt",
                "learning journey, safe journey, begin a journey");

        addWord("w80", "Keen", "/kiːn/", "Adjective",
                "Very eager, enthusiastic, or having a sharp and observant mind.",
                "She is keen to learn five practical phrases before tomorrow's meeting.",
                "eager, sharp, enthusiastic",
                "reluctant, dull, uninterested",
                "keen learner, keen interest, keen eye");

        addWord("w81", "Kindle", "/ˈkɪndəl/", "Verb",
                "To start a small fire, or spark excitement and curiosity in someone.",
                "A great story can kindle a lifelong love for reading English books.",
                "spark, ignite, awaken",
                "extinguish, dampen, quench",
                "kindle interest, kindle hope, kindle a fire");

        addWord("w82", "Kite", "/kaɪt/", "Noun",
                "A light frame covered with paper or cloth that flies in the wind on a long string.",
                "Children laughed as a bright red kite soared high above the terrace.",
                "glider, flyer",
                "anchor, weight",
                "fly a kite, colorful kite, kite string");

        addWord("w83", "Lantern", "/ˈlæntərn/", "Noun",
                "A portable lamp with a protective glass or paper cover around the light.",
                "A warm paper lantern glowed along the quiet street during the festival.",
                "lamp, light, beacon",
                "darkness, shadow",
                "glowing lantern, paper lantern, carry a lantern");

        addWord("w84", "Legacy", "/ˈleɡəsi/", "Noun",
                "Something valuable—like knowledge, kindness, or work—left behind for others.",
                "Sharing helpful knowledge with younger students leaves a proud legacy.",
                "heritage, gift, tradition",
                "oblivion, loss",
                "lasting legacy, leave a legacy, proud legacy");

        addWord("w85", "Luminous", "/ˈluːmɪnəs/", "Adjective",
                "Giving off steady, gentle light; also bright and clear in expression.",
                "The luminous moon lit up the calm lake after midnight.",
                "glowing, radiant, bright",
                "dim, dark, gloomy",
                "luminous glow, luminous sky, luminous idea");

        addWord("w86", "Marvel", "/ˈmɑːrvəl/", "Verb",
                "To feel amazed and full of wonder at something extraordinary.",
                "Tourists often marvel at how peaceful the mountain valley looks at dawn.",
                "wonder, admire, gaze",
                "ignore, dismiss",
                "marvel at, modern marvel, pause to marvel");

        addWord("w87", "Mentor", "/ˈmentɔːr/", "Noun",
                "An experienced, trusted guide who advises and supports someone learning.",
                "A patient mentor helps you fix small mistakes without feeling embarrassed.",
                "guide, coach, advisor",
                "rival, critic",
                "trusted mentor, act as a mentor, mentor support");

        addWord("w88", "Milestone", "/ˈmaɪlstoʊn/", "Noun",
                "An important stage or achievement that marks clear progress along a path.",
                "Reaching a seven-day learning streak is a milestone worth celebrating.",
                "achievement, landmark, step",
                "setback, delay",
                "major milestone, reach a milestone, celebrate a milestone");

        addWord("w89", "Mindful", "/ˈmaɪndfəl/", "Adjective",
                "Paying calm, deliberate attention to the present moment and other people's feelings.",
                "Being mindful of your tone makes every message sound polite and clear.",
                "aware, attentive, thoughtful",
                "careless, oblivious, distracted",
                "be mindful of, mindful habit, stay mindful");

        addWord("w90", "Nurture", "/ˈnɜːrtʃər/", "Verb",
                "To care for, feed, and help a person, plant, or skill grow steadily.",
                "Daily practice helps nurture your confidence until speaking feels natural.",
                "support, cultivate, raise",
                "neglect, stunt, ignore",
                "nurture talent, nurture a habit, nurture growth");

        addWord("w91", "Observe", "/əbˈzɜːrv/", "Verb",
                "To watch and notice carefully so you understand details well.",
                "Observe how fluent speakers pause naturally between complete thoughts.",
                "notice, watch, study",
                "miss, overlook, ignore",
                "observe closely, observe patterns, keen to observe");

        addWord("w92", "Optimism", "/ˈɒptɪmɪzəm/", "Noun",
                "Hopeful confidence that good results are possible with steady effort.",
                "Calm optimism keeps you moving forward even after a difficult test.",
                "hopefulness, positivity, faith",
                "pessimism, despair, gloom",
                "quiet optimism, share optimism, sense of optimism");

        addWord("w93", "Patience", "/ˈpeɪʃəns/", "Noun",
                "The calm ability to wait or keep practicing without getting frustrated.",
                "Language fluency rewards patience and small steps taken every single day.",
                "calmness, endurance, tolerance",
                "impatience, anger, haste",
                "show patience, lose patience, patience pays off");

        addWord("w94", "Pinnacle", "/ˈpɪnəkəl/", "Noun",
                "The highest point of achievement, skill, or mountain height.",
                "Winning the national debate marked the pinnacle of her college years.",
                "peak, summit, height",
                "bottom, base, low point",
                "reach the pinnacle, pinnacle of success, mountain pinnacle");

        addWord("w95", "Pioneer", "/ˌpaɪəˈnɪər/", "Noun",
                "One of the first people to explore a new idea, tool, or field.",
                "She was a pioneer in making mobile language games accessible to everyone.",
                "trailblazer, innovator, founder",
                "follower, imitator",
                "tech pioneer, industry pioneer, true pioneer");

        addWord("w96", "Poise", "/pɔɪz/", "Noun",
                "Calm dignity, self-control, and graceful confidence under pressure.",
                "He answered the tough panel question with remarkable poise and clarity.",
                "composure, grace, balance",
                "awkwardness, panic, nervousness",
                "natural poise, speak with poise, maintain poise");

        addWord("w97", "Precision", "/prɪˈsɪʒən/", "Noun",
                "The quality of being exact, careful, and completely accurate.",
                "Choosing the exact verb adds precision to technical explanations.",
                "accuracy, exactness, clarity",
                "vagueness, error, carelessness",
                "with precision, high precision, precision matters");

        addWord("w98", "Prosper", "/ˈprɒspər/", "Verb",
                "To succeed, grow steadily, and do well over time.",
                "Businesses prosper when they listen closely to customer feedback.",
                "thrive, flourish, succeed",
                "struggle, fail, decline",
                "help communities prosper, continue to prosper, prosper together");

        addWord("w99", "Quest", "/kwest/", "Noun",
                "A long, exciting search or mission to reach an important goal.",
                "Completing all three daily missions turns vocabulary study into a fun quest.",
                "mission, journey, pursuit",
                "retreat, surrender",
                "daily quest, on a quest, noble quest");

        addWord("w100", "Radiant", "/ˈreɪdiənt/", "Adjective",
                "Shining brightly with joy, warmth, or clear natural light.",
                "She had a radiant smile after unlocking Level 5 in the practice arena.",
                "glowing, joyful, bright",
                "dull, gloomy, dim",
                "radiant smile, radiant morning, look radiant");

        addWord("w101", "Refine", "/rɪˈfaɪn/", "Verb",
                "To polish and improve something by making small, smart adjustments.",
                "Reading your paragraph aloud helps you refine awkward sentences quickly.",
                "polish, improve, perfect",
                "ruin, coarsen, neglect",
                "refine your skills, refine a draft, refine the design");

        addWord("w102", "Reflect", "/rɪˈflekt/", "Verb",
                "To think quietly and deeply about your experiences or choices.",
                "Take two minutes at night to reflect on three new words you used today.",
                "ponder, consider, mirror",
                "rush, ignore",
                "reflect on progress, pause to reflect, reflect clearly");

        addWord("w103", "Remarkable", "/rɪˈmɑːrkəbəl/", "Adjective",
                "Unusual, impressive, and definitely worth noticing and remembering.",
                "Making steady progress every morning leads to remarkable fluency in months.",
                "extraordinary, notable, impressive",
                "ordinary, average, forgettable",
                "remarkable progress, remarkable story, truly remarkable");

        addWord("w104", "Resolve", "/rɪˈzɒlv/", "Verb",
                "To find a clear solution to a problem, or decide firmly to do something.",
                "Talking openly helped the two teammates resolve their misunderstanding quickly.",
                "solve, settle, decide",
                "complicate, hesitate, abandon",
                "resolve an issue, firm resolve, resolve differences");

        addWord("w105", "Ripple", "/ˈrɪpəl/", "Noun",
                "A small wave on water, or an effect that spreads outward gradually.",
                "One encouraging word can create a ripple of kindness across a whole team.",
                "wave, wavelets, effect",
                "stillness, calm",
                "ripple effect, water ripple, gentle ripple");

        addWord("w106", "Sanctuary", "/ˈsæŋktʃueri/", "Noun",
                "A safe, peaceful place where you can rest, focus, and feel protected.",
                "The quiet corner library became her favorite sanctuary before exams.",
                "haven, shelter, refuge",
                "danger, chaos, exposure",
                "peaceful sanctuary, quiet sanctuary, find sanctuary");

        addWord("w107", "Serendipity", "/ˌserənˈdɪpəti/", "Noun",
                "The happy luck of finding something valuable or wonderful by surprise.",
                "Meeting a helpful study partner at the bookstore felt like pure serendipity.",
                "good fortune, lucky chance",
                "misfortune, bad luck",
                "pure serendipity, moment of serendipity, happy serendipity");

        addWord("w108", "Shelter", "/ˈʃeltər/", "Noun",
                "A safe structure or protection from bad weather or danger.",
                "Hikers found warm shelter inside a wooden cabin before the rain started.",
                "refuge, cover, protection",
                "exposure, danger",
                "seek shelter, take shelter, warm shelter");

        addWord("w109", "Sincere", "/sɪnˈsɪər/", "Adjective",
                "Honest, genuine, and truly meant from the heart.",
                "A sincere apology repairs trust much faster than a long excuse.",
                "honest, heartfelt, genuine",
                "insincere, fake, hollow",
                "sincere thanks, sincere effort, stay sincere");

        addWord("w110", "Spark", "/spɑːrk/", "Verb",
                "To cause an idea, feeling, or lively conversation to begin suddenly.",
                "Asking one curious question can spark an unforgettable discussion.",
                "ignite, trigger, inspire",
                "extinguish, stop, bore",
                "spark curiosity, spark an idea, bright spark");

        addWord("w111", "Steadfast", "/ˈstedfɑːst/", "Adjective",
                "Loyal, firm, and unchanging in purpose even when things get tough.",
                "Her steadfast routine helped her master hundreds of words in one season.",
                "loyal, firm, unwavering",
                "fickle, unreliable, wavering",
                "steadfast commitment, remain steadfast, steadfast friend");

        addWord("w112", "Summit", "/ˈsʌmɪt/", "Noun",
                "The very top of a mountain, or an important meeting between leaders.",
                "Reaching the mountain summit at sunrise made the steep climb worthwhile.",
                "peak, crest, top",
                "base, valley, bottom",
                "reach the summit, mountain summit, global summit");

        addWord("w113", "Synergy", "/ˈsɪnərdʒi/", "Noun",
                "Combined teamwork that produces better results than working alone.",
                "Daily reading and active quizzes create strong synergy for memory.",
                "teamwork, cooperation, harmony",
                "conflict, division, friction",
                "team synergy, create synergy, natural synergy");

        addWord("w114", "Tenacity", "/təˈnæsəti/", "Noun",
                "Firm determination to keep trying and never give up easily.",
                "With quiet tenacity, he solved every sentence puzzle until he got 100%.",
                "persistence, grit, determination",
                "surrender, weakness, quitting",
                "show tenacity, quiet tenacity, grit and tenacity");

        addWord("w115", "Thrive", "/θraɪv/", "Verb",
                "To grow strong, healthy, and successful in what you do.",
                "Learners thrive when lessons feel encouraging, clear, and playful.",
                "flourish, succeed, bloom",
                "wither, struggle, fail",
                "thrive on challenges, help students thrive, continue to thrive");

        addWord("w116", "Tranquil", "/ˈtræŋkwɪl/", "Adjective",
                "Quiet, calm, and peacefully free from noise or disturbance.",
                "A tranquil morning walk helps clear your mind before starting work.",
                "peaceful, serene, calm",
                "noisy, chaotic, stormy",
                "tranquil morning, tranquil lake, tranquil space");

        addWord("w117", "Triumph", "/ˈtraɪʌmf/", "Noun",
                "A great victory or proud success earned after hard effort.",
                "Speaking fluently during her first client demo felt like a personal triumph.",
                "victory, success, win",
                "defeat, failure, loss",
                "moment of triumph, personal triumph, celebrate triumph");

        addWord("w118", "Vibrant", "/ˈvaɪbrənt/", "Adjective",
                "Full of bright color, life, energy, and warm enthusiasm.",
                "The vibrant marketplace smelled of fresh spices and echoed with music.",
                "lively, colorful, energetic",
                "dull, lifeless, faded",
                "vibrant colors, vibrant community, vibrant energy");

        addWord("w119", "Vivid", "/ˈvɪvɪd/", "Adjective",
                "Clear, bright, and detailed enough to feel almost real in your mind.",
                "Using vivid examples makes your stories easy for everyone to picture.",
                "clear, bright, graphic",
                "vague, faded, dull",
                "vivid memory, vivid description, vivid colors");

        addWord("w120", "Wisdom", "/ˈwɪzdəm/", "Noun",
                "Deep good judgment learned through experience, reflection, and patience.",
                "True wisdom means knowing when to listen carefully and when to speak clearly.",
                "insight, judgment, understanding",
                "folly, foolishness, ignorance",
                "words of wisdom, gain wisdom, practical wisdom");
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
