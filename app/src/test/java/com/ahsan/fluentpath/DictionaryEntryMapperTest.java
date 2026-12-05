package com.ahsan.fluentpath;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.ahsan.fluentpath.data.remote.DictionaryApiResponse;
import com.ahsan.fluentpath.data.remote.DictionaryEntryMapper;
import com.ahsan.fluentpath.data.remote.IndianLanguage;
import com.ahsan.fluentpath.model.Word;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

/**
 * JVM unit tests verifying Free Dictionary API mapping and the 12 Indian languages configuration.
 */
public class DictionaryEntryMapperTest {

    @Test
    public void mapsCompleteApiResponseToWordModel() {
        DictionaryApiResponse.PhoneticDto phoneticDto = new DictionaryApiResponse.PhoneticDto();
        phoneticDto.text = "/rɪˈzɪliənt/";

        DictionaryApiResponse.DefinitionDto defDto = new DictionaryApiResponse.DefinitionDto();
        defDto.definition = "Able to recover quickly from setbacks.";
        defDto.example = "She stayed resilient during exams.";
        defDto.synonyms = Arrays.asList("adaptable", "strong");
        defDto.antonyms = Collections.singletonList("fragile");

        DictionaryApiResponse.MeaningDto meaningDto = new DictionaryApiResponse.MeaningDto();
        meaningDto.partOfSpeech = "adjective";
        meaningDto.definitions = Collections.singletonList(defDto);
        meaningDto.synonyms = Collections.singletonList("flexible");

        DictionaryApiResponse.EntryDto entry = new DictionaryApiResponse.EntryDto();
        entry.word = "resilient";
        entry.phonetics = Collections.singletonList(phoneticDto);
        entry.meanings = Collections.singletonList(meaningDto);

        Word result = DictionaryEntryMapper.toWord(Collections.singletonList(entry));
        assertNotNull(result);
        assertEquals("Resilient", result.getWord());
        assertEquals("/rɪˈzɪliənt/", result.getPronunciation());
        assertEquals("Adjective", result.getPartOfSpeech());
        assertEquals("Able to recover quickly from setbacks.", result.getMeaning());
        assertEquals("She stayed resilient during exams.", result.getExample());
        assertEquals("flexible, adaptable, strong", result.getSynonyms());
        assertEquals("fragile", result.getAntonyms());
    }

    @Test
    public void generatesRealLifeExampleWhenApiOmitsExampleAndCovers12Languages() {
        DictionaryApiResponse.DefinitionDto defDto = new DictionaryApiResponse.DefinitionDto();
        defDto.definition = "A toy frame flown in the wind at the end of a string.";
        defDto.example = null;

        DictionaryApiResponse.MeaningDto meaningDto = new DictionaryApiResponse.MeaningDto();
        meaningDto.partOfSpeech = "noun";
        meaningDto.definitions = Collections.singletonList(defDto);

        DictionaryApiResponse.EntryDto entry = new DictionaryApiResponse.EntryDto();
        entry.word = "kite";
        entry.meanings = Collections.singletonList(meaningDto);

        Word result = DictionaryEntryMapper.toWord(Collections.singletonList(entry));
        assertNotNull(result);
        assertEquals("Kite", result.getWord());
        assertEquals(
                "In daily life, seeing a kite helps you remember what the word means.",
                result.getExample()
        );
        assertNull(DictionaryEntryMapper.toWord(Collections.emptyList()));
        assertEquals(12, IndianLanguage.getAll().size());
    }
}
