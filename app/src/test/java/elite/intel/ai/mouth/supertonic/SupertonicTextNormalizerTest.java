package elite.intel.ai.mouth.supertonic;

import elite.intel.i18n.Language;
import elite.intel.util.StringUtls;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupertonicTextNormalizerTest {

    @Test
    void keepsLongUppercaseWordsTogether() {
        assertEquals("RIATTIVA il elle elle emme",
                SupertonicTextNormalizer.normalize("RIATTIVA il LLM", Language.IT));
    }

    @Test
    void spellsEnglishAcronymsUsingEnglishLetterNames() {
        assertEquals("Connected to ell ell em",
                SupertonicTextNormalizer.normalize("Connected to LLM", Language.EN));
    }

    @Test
    void spellsAcronymsUsingLetterNamesForEverySupportedLanguage() {
        assertEquals("ell ell em", SupertonicTextNormalizer.normalize("LLM", Language.EN));
        assertEquals("ell ell emm", SupertonicTextNormalizer.normalize("LLM", Language.DE));
        assertEquals("elle elle emme", SupertonicTextNormalizer.normalize("LLM", Language.FR));
        assertEquals("ele ele eme", SupertonicTextNormalizer.normalize("LLM", Language.ES));
        assertEquals("elle elle emme", SupertonicTextNormalizer.normalize("LLM", Language.IT));
        assertEquals("ele ele eme", SupertonicTextNormalizer.normalize("LLM", Language.PT));
        assertEquals("ele ele eme", SupertonicTextNormalizer.normalize("LLM", Language.PTBZ));
    }

    @Test
    void readsMarkNumbersInEverySupportedLanguage() {
        assertEquals("mark one, mark two", SupertonicTextNormalizer.normalize("MK I, MK II", Language.EN));
        assertEquals("Mark eins, Mark zwei", SupertonicTextNormalizer.normalize("MK I, MK II", Language.DE));
        assertEquals("mark un, mark deux", SupertonicTextNormalizer.normalize("MK I, MK II", Language.FR));
        assertEquals("mark uno, mark dos", SupertonicTextNormalizer.normalize("MK I, MK II", Language.ES));
        assertEquals("mark uno, mark due", SupertonicTextNormalizer.normalize("MK I, MK II", Language.IT));
        assertEquals("mark um, mark dois", SupertonicTextNormalizer.normalize("MK I, MK II", Language.PT));
        assertEquals("mark um, mark dois", SupertonicTextNormalizer.normalize("MK I, MK II", Language.PTBZ));
        assertEquals("марк один, марк два", SupertonicTextNormalizer.normalize("MK I, MK II", Language.RU));
        assertEquals("марк один, марк два", SupertonicTextNormalizer.normalize("MK I, MK II", Language.UK));
    }

    @Test
    void readsShipMarkNumbersWithOrWithoutSpacesAndRegardlessOfCase() {
        assertEquals("Kestrel mark two, Krait mark two, Cobra mark three, Viper mark four, Cobra mark five.",
                SupertonicTextNormalizer.normalize(
                        "Kestrel Mk II, Krait MkII, Cobra MkIII, Viper MKIV, Cobra mkv.", Language.EN));
    }

    @Test
    void readsMarkAbbreviatedWithADot() {
        assertEquals("Cobra mark three, Krait mark two",
                SupertonicTextNormalizer.normalize("Cobra Mk. III, Krait Mk.II", Language.EN));
    }

    @Test
    void readsMarkWrittenOut() {
        assertEquals("Cobra mark three, Viper mark four, Krait mark two",
                SupertonicTextNormalizer.normalize("Cobra Mark III, Viper mark IV, Krait MARK II", Language.EN));
    }

    @Test
    void leavesTheWordMarkAloneWhenNoHullNumeralFollows() {
        assertEquals("Mark I think, mark v here",
                SupertonicTextNormalizer.normalize("Mark I think, mark v here", Language.EN));
    }

    @Test
    void readsMarkWrittenInCyrillic() {
        assertEquals("Кобра марк три, Кобра марк четыре, Кобра марк пять, Кобра марк два",
                SupertonicTextNormalizer.normalize("Кобра Мк III, Кобра МК IV, Кобра мк. V, Кобра Марк II", Language.RU));
        assertEquals("Кобра марк три",
                SupertonicTextNormalizer.normalize("Кобра Мк III", Language.UK));
    }

    @Test
    void doesNotMatchPartsOfLongerWordsOrUnsupportedRomanNumerals() {
        assertEquals("remark MkIIx MkII2 _MkII MkII_ MkVI",
                SupertonicTextNormalizer.normalize("remark MkIIx MkII2 _MkII MkII_ MkVI", Language.EN));
    }

    @Test
    void spellsEliteRanksInEverySupportedLanguage() {
        assertEquals("Elite one, Elite two", SupertonicTextNormalizer.normalize("Elite I, Elite II", Language.EN));
        assertEquals("Elite eins, Elite zwei", SupertonicTextNormalizer.normalize("Elite I, Elite II", Language.DE));
        assertEquals("Élite un, Élite deux", SupertonicTextNormalizer.normalize("Élite I, Élite II", Language.FR));
        assertEquals("Élite uno, Élite dos", SupertonicTextNormalizer.normalize("Élite I, Élite II", Language.ES));
        assertEquals("e lit uno, e lit due", SupertonicTextNormalizer.normalize("Elite I, Elite II", Language.IT));
        assertEquals("Elite um, Elite dois", SupertonicTextNormalizer.normalize("Elite I, Elite II", Language.PT));
        assertEquals("Elite um, Elite dois", SupertonicTextNormalizer.normalize("Elite I, Elite II", Language.PTBZ));
        assertEquals("Элита один, Элита два", SupertonicTextNormalizer.normalize("Элита I, Элита II", Language.RU));
        assertEquals("Еліта один, Еліта два", SupertonicTextNormalizer.normalize("Еліта I, Еліта II", Language.UK));
    }

    @Test
    void spellsAllEliteRanksAndKeepsTheUnnumberedRank() {
        assertEquals("Elite, Elite one, Elite two, Elite three, Elite four, ELITE five.",
                SupertonicTextNormalizer.normalize(
                        "Elite, Elite I, Elite II, Elite III, Elite IV, ELITE V.", Language.EN));
        assertEquals("élite три, ÉLITE четыре, ЭЛИТА пять",
                SupertonicTextNormalizer.normalize("élite III, ÉLITE IV, ЭЛИТА V", Language.RU));
    }

    @Test
    void doesNotTreatOtherWordsOrIncompleteEliteRankMatchesAsRanks() {
        assertEquals("Superelìte IIx, e lit i pilòti, e lit IIx",
                SupertonicTextNormalizer.normalize("Superelite IIx, Elite i piloti, Elite IIx", Language.IT));
    }

    @Test
    void doesNotReadThePronounAfterEliteAsARank() {
        assertEquals("Now that you are Elite I can open the door.",
                SupertonicTextNormalizer.normalize("Now that you are Elite I can open the door.", Language.EN));
        assertEquals("Since you reached Elite I think you are ready.",
                SupertonicTextNormalizer.normalize("Since you reached Elite I think you are ready.", Language.EN));
    }

    @Test
    void spellsNumbersInHyphenatedSystemCodes() {
        assertEquals("see twelve dash thirty four",
                SupertonicTextNormalizer.normalize("c12-34", Language.EN));
        assertEquals("ci dodici trattino trenta quattro",
                SupertonicTextNormalizer.normalize("c12-34", Language.IT));
    }

    @Test
    void spellsLettersAndNumbersInCodes() {
        assertEquals("enne gi sessanta cinque di sessanta cinque",
                SupertonicTextNormalizer.normalize("NG65 D65", Language.IT));
        assertEquals("enne gi sessanta cinque di sessanta cinque",
                SupertonicTextNormalizer.normalize("NG65 d65", Language.IT));
    }

    @Test
    void spellsItalianDecimalValuesAttachedToSingleLetterUnits() {
        assertEquals("gravità zero virgola tre cinque gi",
                SupertonicTextNormalizer.normalize("gravità 0.35G", Language.IT));
    }

    @Test
    void spellsDecimalValuesAttachedToSingleLetterUnitsInEnglish() {
        assertEquals("gravity zero point three five gee",
                SupertonicTextNormalizer.normalize("gravity 0.35G", Language.EN));
    }

    @Test
    void acceptsCommaAsItalianDecimalSeparator() {
        assertEquals("gravità tre virgola tre otto gi",
                SupertonicTextNormalizer.normalize("gravità 3,38G", Language.IT));
    }

    @Test
    void preservesPunctuationAfterDecimalUnits() {
        assertEquals("gravity zero point three five gee, next",
                SupertonicTextNormalizer.normalize("gravity 0.35G, next", Language.EN));
    }

    @Test
    void spellsItalianCommaDecimalCoordinatesAsWholeDecimals() {
        assertEquals("Coordinàte del Sole Flickiàno: cento trenta cinque virgola due tre quattro, "
                        + "cento venti tré virgola quattro cinque sei, zero virgola zero zero uno.",
                SupertonicTextNormalizer.normalize(
                        "Coordinate del Sole Flickiano: 135,234, 123,456, 0.001.", Language.IT));
    }

    @Test
    void spellsItalianDecimalsWithGroupedThousands() {
        assertEquals("valóre mille due cento trenta quattro virgola cinque sei",
                SupertonicTextNormalizer.normalize("valore 1.234,56", Language.IT));
    }

    @Test
    void separatesItalianNumberComponentsForSpeech() {
        assertEquals("cento trenta sei",
                SupertonicTextNormalizer.normalize("136", Language.IT));
        assertEquals("mille due cento trenta quattro",
                SupertonicTextNormalizer.normalize("1234", Language.IT));
        assertEquals("one hundred thirty-six",
                SupertonicTextNormalizer.normalize("136", Language.EN));
    }

    @Test
    void keepsAnElidedItalianNumberComponentJoined() {
        assertEquals("ventuno ventotto trentuno novantotto",
                SupertonicTextNormalizer.normalize("21 28 31 98", Language.IT));
        assertEquals("centotto cento uno cento ventuno",
                SupertonicTextNormalizer.normalize("108 101 121", Language.IT));
        assertEquals("ventun mila due mila uno",
                SupertonicTextNormalizer.normalize("21000 2001", Language.IT));
    }

    @Test
    void spellsOnlyShortLetterRunsBeforeANumber() {
        assertEquals("Deploying ess ar vee one now",
                SupertonicTextNormalizer.normalize("Deploying SRV1 now", Language.EN));
        assertEquals("version2", SupertonicTextNormalizer.normalize("version2", Language.EN));
    }

    @Test
    void readsSeveralThousandsGroupsAsOneNumberWhicheverSeparatorTheModelUsed() {
        assertEquals("Hai un milione due cento trenta quattro mila cinque cento sessanta sette crediti.",
                SupertonicTextNormalizer.normalize("Hai 1,234,567 crediti.", Language.IT));
        assertEquals("Hai un milione due cento trenta quattro mila cinque cento sessanta sette crediti.",
                SupertonicTextNormalizer.normalize("Hai 1.234.567 crediti.", Language.IT));
        assertEquals("You have one million two hundred thirty-four thousand five hundred sixty-seven credits.",
                SupertonicTextNormalizer.normalize("You have 1,234,567 credits.", Language.EN));
    }

    @Test
    void readsALoneDotGroupAsThousandsWhereTheDecimalIsAComma() {
        assertEquals("Hai mille crediti.", SupertonicTextNormalizer.normalize("Hai 1.000 crediti.", Language.IT));
        assertEquals("venti cinque mila", SupertonicTextNormalizer.normalize("25.000", Language.IT));
        for (Language language : Language.values()) {
            if (language == Language.EN || language == Language.IT) continue;
            assertEquals(SupertonicTextNormalizer.normalize("1000", language),
                    SupertonicTextNormalizer.normalize("1.000", language), language.name());
        }
    }

    @Test
    void aLoneGroupAfterZeroOrAfterACommaStaysADecimalWhereTheDecimalIsAComma() {
        assertEquals("zero virgola zero zero uno", SupertonicTextNormalizer.normalize("0.001", Language.IT));
        assertEquals("cento trenta cinque virgola due tre quattro",
                SupertonicTextNormalizer.normalize("135,234", Language.IT));
    }

    @Test
    void aLoneDotGroupStaysADecimalInEnglish() {
        assertEquals("one point two three four", SupertonicTextNormalizer.normalize("1.234", Language.EN));
    }

    @Test
    void readsAFractionAfterTheOtherSeparatorAsGrouping() {
        assertEquals("one thousand two hundred thirty-four point five",
                SupertonicTextNormalizer.normalize("1,234.5", Language.EN));
        assertEquals("mille due cento trenta quattro virgola cinque",
                SupertonicTextNormalizer.normalize("1,234.5", Language.IT));
    }

    @Test
    void readsASingleCommaGroupAsThousandsOnlyInEnglish() {
        assertEquals("one thousand two hundred thirty-four tons",
                SupertonicTextNormalizer.normalize("1,234 tons", Language.EN));
        assertEquals("zero virgola zero zero uno",
                SupertonicTextNormalizer.normalize("0.001", Language.IT));
    }

    @Test
    void spellsWholeSectorCodes() {
        assertEquals("Synuefe ex oh dash ar bee nineteen dash three",
                SupertonicTextNormalizer.normalize("Synuefe XO-R b19-3", Language.EN));
        assertEquals("Swoilz ay ay dash ay aitch zero",
                SupertonicTextNormalizer.normalize("Swoilz AA-A h0", Language.EN));
        assertEquals("Col two hundred eighty-five Sector ex why dash zee see twelve dash thirty four",
                SupertonicTextNormalizer.normalize("Col 285 Sector XY-Z c12-34", Language.EN));
        assertEquals("Synuefe iks oh Bindestrich err beh neunzehn Bindestrich drei",
                SupertonicTextNormalizer.normalize("Synuefe XO-R b19-3", Language.DE));
    }

    @Test
    void keepsSingleUppercaseLettersUnchanged() {
        assertEquals("A new ship",
                SupertonicTextNormalizer.normalize("A new ship", Language.EN));
    }

    @ParameterizedTest
    @MethodSource("singleLettersBeforePunctuation")
    void spellsSingleUppercaseLettersBeforePunctuation(String written, Language language, String spoken) {
        assertEquals(spoken, SupertonicTextNormalizer.normalize(written, language));
    }

    static Stream<Arguments> singleLettersBeforePunctuation() {
        return Stream.of(
                Arguments.of("W.", Language.EN, "double you."),
                Arguments.of("Ready W. now", Language.EN, "Ready double you. now"),
                Arguments.of("A, B! C?", Language.EN, "ay, bee! see?"),
                Arguments.of("Y,", Language.IT, "ipsilon,"),
                Arguments.of("B, C! Y?", Language.IT, "bi, ci! ipsilon?"),
                Arguments.of("w.", Language.EN, "w."));
    }

    @Test
    void spellsUnpunctuatedSingleUppercaseLettersOnlyInItalian() {
        assertEquals("type Y", SupertonicTextNormalizer.normalize("type Y", Language.EN));
        assertEquals("tipo ipsilon", SupertonicTextNormalizer.normalize("tipo Y", Language.IT));
    }

    @ParameterizedTest
    @MethodSource("bodyLettersAfterNumbers")
    void spellsBodyLettersAfterANumber(String written, Language language, String spoken) {
        assertEquals(spoken, SupertonicTextNormalizer.normalize(written, language));
    }

    static Stream<Arguments> bodyLettersAfterNumbers() {
        return Stream.of(
                Arguments.of("near planet six a.", Language.EN, "near planet six ay."),
                Arguments.of("near planet 6 a.", Language.EN, "near planet six ay."),
                Arguments.of("orbiting 2 c a, landing", Language.EN, "orbiting two see ay, landing"),
                Arguments.of("Body 4 b", Language.DE, "Body vier beh"),
                Arguments.of("planète 21 a.", Language.FR, "planète vingt-et-un a."),
                Arguments.of("five a side", Language.EN, "five a side"),
                Arguments.of("cinque e mezzo", Language.IT, "cinque e mezzo"),
                Arguments.of("de 5 a 10.", Language.ES, "de cinco a diez."),
                Arguments.of("we have a.", Language.EN, "we have a."));
    }

    @ParameterizedTest
    @MethodSource("singleLettersJoinedToAWord")
    void leavesSingleUppercaseLettersJoinedToAWord(String written, Language language) {
        String spoken = language == Language.IT
                && written.equals("L'unico mercato. C'è un problema. D'accordo")
                ? "L'unico mercàto. C'è un problema. D'accordo"
                : written;
        assertEquals(spoken, SupertonicTextNormalizer.normalize(written, language));
    }

    static Stream<Arguments> singleLettersJoinedToAWord() {
        return Stream.of(
                Arguments.of("I'm plotting a route. I'll tell you.", Language.EN),
                Arguments.of("L'unico mercato. C'è un problema. D'accordo", Language.IT),
                Arguments.of("L’astronave", Language.IT),
                Arguments.of("C'est fait. J'ai trouvé l'équipage.", Language.FR));
    }

    @Test
    void spellsItalianClassLettersWithItalianNames() {
        assertEquals("classe ipsilon",
                SupertonicTextNormalizer.normalize("classe Y", Language.IT));
        assertEquals("Classe ipsilon",
                SupertonicTextNormalizer.normalize("Classe Y", Language.IT));
        assertEquals("classe a",
                SupertonicTextNormalizer.normalize("classe a", Language.IT));
        assertEquals("classe bi",
                SupertonicTextNormalizer.normalize("classe b", Language.IT));
        assertEquals("classe ix",
                SupertonicTextNormalizer.normalize("classe x", Language.IT));
    }

    @Test
    void marksItalianStressOnSupportedVowels() {
        String normalized = SupertonicTextNormalizer.normalize(
                "Svegliati e ascoltami, bussola", Language.IT);
        String imperative = SupertonicTextNormalizer.normalize(
                "Ricordati che", Language.IT);
        String sentenceInitialImperative = SupertonicTextNormalizer.normalize(
                "Disegnati un trattino", Language.IT);
        String contextualPast = SupertonicTextNormalizer.normalize(
                "Ci siamo ricordati di fare carburante", Language.IT);
        String finalVowelGroup = SupertonicTextNormalizer.normalize(
                "che nostalgia. Disegnati un trattino e via", Language.IT);

        assertEquals("Sveglia ti e ascolta mi, bussola", normalized);
        assertEquals("Ricorda ti che", imperative);
        assertEquals("Disegna ti un trattìno", sentenceInitialImperative);
        assertEquals("Ci siamo ricordàti di fare carburànte", contextualPast);
        assertEquals("che nostalgìa. Disegna ti un trattìno e via", finalVowelGroup);
    }

    @Test
    void separatesItalianImperativeCliticsWithoutSplittingPastParticiples() {
        assertEquals("Riattiva ti, sveglia ti e ascolta mi; scegli ne una e ricorda ti di "
                        + "prender ti cura della nave. Poi ferma ti, attiva la, lascia mi leggere "
                        + "il messàggio, prepara ti e dimentica lo.",
                SupertonicTextNormalizer.normalize(
                        "Riattivati, svegliati e ascoltami; scegline una e ricordati di "
                                + "prenderti cura della nave. Poi fermati, attivala, lasciami leggere "
                                + "il messaggio, preparati e dimenticalo.",
                        Language.IT));
        assertEquals("Ci siamo ricordàti e i mòduli sono stati riattivàti.",
                SupertonicTextNormalizer.normalize(
                        "Ci siamo ricordati e i moduli sono stati riattivati.", Language.IT));
    }

    @Test
    void separatesImperativeAfterLeadingLaughTags() {
        String normalized = SupertonicTextNormalizer.normalize(
                ", , <laugh> <laugh> <laugh> portati un termosifone che fa freddo", Language.IT);

        assertTrue(normalized.contains("porta ti"), normalized);
    }

    @Test
    void recognizesImperativeCueAcrossVoiceTags() {
        String normalized = SupertonicTextNormalizer.normalize(
                "Poi <laugh> portati un termosifone", Language.IT);

        assertTrue(normalized.contains("porta ti"), normalized);
    }

    @Test
    void separatesImperativeAfterItalianDiscourseCues() {
        for (String cue : new String[]{"dai", "su", "forza", "avanti", "orsù", "presto"}) {
            String normalized = SupertonicTextNormalizer.normalize(
                    cue + ", portati un termosifone che fa freddo", Language.IT);

            assertTrue(normalized.contains("porta ti"), cue + ": " + normalized);
        }
    }

    @Test
    void addsPauseAfterDiscourseCueBeforeImperativeClitic() {
        String normalized = SupertonicTextNormalizer.normalize(
                "dai portati un termosifone che fa freddo", Language.IT);

        assertTrue(normalized.contains("dai, porta ti"), normalized);
    }

    @Test
    void marksEarlyItalianStressForCadaveri() {
        assertEquals("cadàveri",
                SupertonicTextNormalizer.normalize("cadaveri", Language.IT));
    }

    @Test
    void marksItalianStressForSincronia() {
        assertEquals("Siamo fuòri sincronìa nei radar installàti.",
                SupertonicTextNormalizer.normalize(
                        "Siamo fuori sincronia nei radar installati.", Language.IT));
    }

    @Test
    void marksItalianStressForTotale() {
        assertEquals("totàle",
                SupertonicTextNormalizer.normalize("totale", Language.IT));
    }

    @Test
    void doesNotSplitMortaleAsAnImperativeClitic() {
        assertEquals("Mortàle",
                SupertonicTextNormalizer.normalize("Mortale", Language.IT));
    }

    @Test
    void marksItalianStressForNavigationTerms() {
        assertEquals("Atterràggio alla colònia, pianeta sìncrono.",
                SupertonicTextNormalizer.normalize(
                        "Atterraggio alla colonia, pianeta sincrono.", Language.IT));
        assertEquals("pianìssimo",
                SupertonicTextNormalizer.normalize("pianissimo", Language.IT));
    }

    @Test
    void splitsItalianWakeAndListenImperativesFromTheirClitics() {
        assertEquals("Riattiva ti, sveglia ti e ascolta mi",
                SupertonicTextNormalizer.normalize(
                        "Riattivati, svegliati e ascoltami", Language.IT));
    }

    @Test
    void splitsWakeImperativeFollowingTheImperativeOfDire() {
        assertEquals("Di' sveglia ti, oppure premi riattìva",
                SupertonicTextNormalizer.normalize(
                        "Di' svegliati, oppure premi riattiva", Language.IT));
    }

    @Test
    void marksRegularItalianStressWhenSupertonicSupportsTheVowelAccent() {
        assertEquals("Buonasera capitàno!",
                SupertonicTextNormalizer.normalize("Buonasera capitano!", Language.IT));
    }

    @Test
    void preservesExplicitItalianStressThatDisambiguatesMeaning() {
        assertEquals("capitàno, càpitano.",
                SupertonicTextNormalizer.normalize("capitàno, càpitano.", Language.IT));
    }

    @Test
    void leavesItalianWordsAloneInOtherLanguages() {
        String text = "riattivati anomalie binding BindForge scegline prenderti fermati attivala";
        assertEquals(text, SupertonicTextNormalizer.normalize(text, Language.EN));
    }

    /**
     * "A-rated" also guards that the letter is not spelled out: it stands before a space, not before punctuation.
     */
    @Test
    void aHyphenThatJoinsWordsOrNumbersIsReadAsASpace() {
        assertEquals("Ninety five percent, A rated, five ten jumps, Type nine.",
                SupertonicTextNormalizer.normalize("Ninety-five percent, A-rated, 5-10 jumps, Type-9.", Language.EN));
    }

    @Test
    void aNumberAfterABracketKeepsItsSign() {
        assertEquals("Cold world (minus two hundred eleven Celsius)",
                SupertonicTextNormalizer.normalize("Cold world (-211 Celsius)", Language.EN));
    }

    /**
     * Supertonic can read a bare dash as "minus": "Surface temperature - 150" would be heard as a negative one.
     */
    @Test
    void aDashUsedAsAPauseIsReadAsAComma() {
        assertEquals("Surface temperature, one hundred fifty Celsius.",
                SupertonicTextNormalizer.normalize("Surface temperature - 150 Celsius.", Language.EN));
        assertEquals("Materials, iron, nickel.",
                SupertonicTextNormalizer.normalize("Materials, - iron - nickel.", Language.EN));
    }

    @Test
    void degreesCelsiusAreSaidInTheVoicesLanguage() {
        assertEquals("The surface is minus two hundred eleven degrees Celsius.",
                SupertonicTextNormalizer.normalize("The surface is -211°C.", Language.EN));
        assertEquals("Oberfläche minus zweihundertelf Grad Celsius.",
                SupertonicTextNormalizer.normalize("Oberfläche -211 °C.", Language.DE));
        assertEquals("Поверхность минус двести одиннадцать по Цельсию.",
                SupertonicTextNormalizer.normalize("Поверхность -211 °C.", Language.RU));
        assertEquals("Superficie menos doscientos once grados Celsius.",
                SupertonicTextNormalizer.normalize("Superficie -211 ºC.", Language.ES));
    }

    @Test
    void anyOtherDegreeSignIsNotRead() {
        assertEquals("Heading two hundred seventy.", SupertonicTextNormalizer.normalize("Heading 270°.", Language.EN));
    }

    @Test
    void aMarkWrittenWithAHyphenIsStillAMark() {
        assertEquals("Cobra mark three", SupertonicTextNormalizer.normalize("Cobra Mk-III", Language.EN));
    }

    /**
     * The approach announcement goes through the LLM, so the voice gets whatever form it wrote the temperature in.
     * Each must be heard with its sign and its unit: the sanitizer runs first, as in the voice.
     */
    @ParameterizedTest
    @MethodSource("temperatureLines")
    void aTemperatureLineIsHeardWithItsSign(Language language, String written, String heard) {
        assertEquals(heard, SupertonicTextNormalizer.normalize(StringUtls.sanitizeTts(written), language));
    }

    static Stream<Arguments> temperatureLines() {
        return Stream.of(
                Arguments.of(Language.EN, "Surface Temperature: -211 Celsius.",
                        "Surface Temperature, minus two hundred eleven Celsius."),
                Arguments.of(Language.EN, "Surface Temperature: 150 Celsius.",
                        "Surface Temperature, one hundred fifty Celsius."),
                Arguments.of(Language.EN, "Cold world (-211 °C), gravity 0.3 G.",
                        "Cold world (minus two hundred eleven degrees Celsius), gravity zero point three gee."),
                Arguments.of(Language.EN, "Temperature:-211.5 Celsius.",
                        "Temperature, minus two hundred eleven point five Celsius."),
                Arguments.of(Language.DE, "Oberflächentemperatur: -211 Grad Celsius.",
                        "Oberflächentemperatur, minus zweihundertelf Grad Celsius."));
    }

    @Test
    void aSectorCodeReachesTheNormalizerWhole() {
        assertEquals("Jumping to Synuefe ex oh dash ar bee nineteen dash three.",
                SupertonicTextNormalizer.normalize(StringUtls.sanitizeTts("Jumping to Synuefe XO-R b19-3."),
                        Language.EN));
    }

    @Test
    void saysItalianUnitSymbolsAsWords() {
        assertEquals("cinque ore e trenta minuti",
                SupertonicTextNormalizer.normalize("5 h e 30 min", Language.IT));
        assertEquals("tra dieci secóndi", SupertonicTextNormalizer.normalize("tra 10s", Language.IT));
        assertEquals("dodici chilometri", SupertonicTextNormalizer.normalize("12 km", Language.IT));
    }

    @Test
    void saysOneOfAnItalianUnitInTheSingular() {
        assertEquals("un chilometro, un'ora, un minuto, un secondo",
                SupertonicTextNormalizer.normalize("1 km, 1 h, 1 min, 1 s", Language.IT));
    }

    @Test
    void leavesItalianUnitWordsWithoutACountAlone() {
        assertEquals("distànza in chilometri", SupertonicTextNormalizer.normalize("distanza in km", Language.IT));
    }

    @Test
    void leavesUnitSymbolsInOtherLanguagesToTheExistingRules() {
        assertEquals("five aitch", SupertonicTextNormalizer.normalize("5 h", Language.EN));
    }

    @ParameterizedTest
    @MethodSource("scaledAmounts")
    void saysAScaledAmountAsTheWholeNumber(Language language, String written, String spoken) {
        assertEquals(spoken, SupertonicTextNormalizer.normalize(written, language));
    }

    private static Stream<Arguments> scaledAmounts() {
        return Stream.of(
                // The report: "млн" spelled, and the amount said as a fraction (Krondor, 2026-12-22).
                Arguments.of(Language.RU, "На счету 6,7 млн кредитов.",
                        "На счету шесть миллионов семьсот тысяч кредитов."),
                Arguments.of(Language.RU, "6,7 млн. кредитов", "шесть миллионов семьсот тысяч кредитов"),
                Arguments.of(Language.RU, "Стоимость 6,7 млн.", "Стоимость шесть миллионов семьсот тысяч."),
                Arguments.of(Language.RU, "1,2 млрд кредитов", "один миллиард двести миллионов кредитов"),
                Arguments.of(Language.RU, "6,7 миллиона кредитов", "шесть миллионов семьсот тысяч кредитов"),
                Arguments.of(Language.RU, "15 тыс. кредитов", "пятнадцать тысяч кредитов"),
                Arguments.of(Language.UK, "6,7 млн кредитів", "шість мільйонів сімсот тисяч кредитів"),
                Arguments.of(Language.EN, "You have 6.7M credits.",
                        "You have six million seven hundred thousand credits."),
                Arguments.of(Language.EN, "You have 6.7m credits.",
                        "You have six million seven hundred thousand credits."),
                Arguments.of(Language.EN, "Worth 500k.", "Worth five hundred thousand."),
                Arguments.of(Language.EN, "Worth 1.25 bn credits", "Worth one billion two hundred fifty million credits"),
                Arguments.of(Language.EN, "Worth 2.5 million credits", "Worth two million five hundred thousand credits"),
                Arguments.of(Language.DE, "6,7 Mio. Credits", "sechs Millionen siebenhunderttausend Credits"),
                Arguments.of(Language.ES, "2,5 mil millones de créditos",
                        "dos mil quinientos millones de créditos"),
                Arguments.of(Language.FR, "6,7 M crédits", "six millions sept cent mille crédits"),
                Arguments.of(Language.PTBZ, "6,7 mi créditos", "seis milhões e setecentos mil créditos"));
    }

    @Test
    void leavesALetterThatIsNotAScaleAlone() {
        // A star, a temperature: a single letter is a scale only run into its number or before credits.
        assertEquals("Wolf three hundred fifty-nine bee.",
                SupertonicTextNormalizer.normalize("Wolf 359 B.", Language.EN));
        assertEquals("five thousand seven hundred seventy-eight K",
                SupertonicTextNormalizer.normalize("5778 K", Language.EN));
    }

    @ParameterizedTest
    @MethodSource("lengths")
    void saysALengthUnitAsAWordAgreeingWithItsCount(Language language, String written, String spoken) {
        assertEquals(spoken, SupertonicTextNormalizer.normalize(written, language));
    }

    private static Stream<Arguments> lengths() {
        return Stream.of(
                Arguments.of(Language.EN, "Target at 300 m.", "Target at three hundred meters."),
                Arguments.of(Language.EN, "1 km", "one kilometer"),
                Arguments.of(Language.EN, "Station at 1,234 Ls", "Station at one thousand two hundred thirty-four light seconds"),
                Arguments.of(Language.EN, "Jump of 3.4 ly", "Jump of three point four light years"),
                Arguments.of(Language.RU, "Цель в 300 м.", "Цель в триста метров."),
                Arguments.of(Language.RU, "2 км", "два километра"),
                Arguments.of(Language.RU, "21 км", "двадцать один километр"),
                Arguments.of(Language.RU, "21 Ls", "двадцать одна световая секунда"),
                Arguments.of(Language.RU, "22 Ls", "двадцать две световые секунды"),
                Arguments.of(Language.RU, "5 ly", "пять световых лет"),
                Arguments.of(Language.RU, "2,5 км", "две целых пять десятых километра"),
                Arguments.of(Language.UK, "3 км", "три кілометри"),
                Arguments.of(Language.DE, "1 km", "ein Kilometer"),
                Arguments.of(Language.DE, "1 Ls", "eine Lichtsekunde"),
                Arguments.of(Language.ES, "1 km", "un kilómetro"),
                Arguments.of(Language.ES, "21 km", "veintiún kilómetros"),
                Arguments.of(Language.FR, "21 Ls", "vingt-et-une secondes lumière"),
                Arguments.of(Language.IT, "300 m", "tre cento metri"),
                Arguments.of(Language.PTBZ, "2 km", "dois quilômetros"));
    }

    @Test
    void leavesTheMinutesOfADurationAlone() {
        assertEquals("3h 20m", SupertonicTextNormalizer.normalize("3h 20m", Language.EN));
        assertEquals("three h twenty em", SupertonicTextNormalizer.normalize("3 h 20 m", Language.EN));
    }
}
