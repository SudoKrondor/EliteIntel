package elite.intel.ai.brain.i18n.pl;

import elite.intel.ai.brain.i18n.InputNormalizerProvider;

import java.util.Set;

/**
 * Polish input filters; acoustic corrections can be added when Polish STT mishears are characterised.
 */
public class PolishInputNormalizerRules implements InputNormalizerProvider {

    @Override
    public Set<String> stopWords() {
        return Set.of(
                "na", "do", "od", "ze", "we", "za", "po", "dla", "lub", "albo", "przy", "nad", "pod", "bez", "obok",
                "przez", "między", "przed", "że", "jak", "co", "to", "ten", "ta", "te", "żeby", "też", "także",
                "jeśli", "jego", "jej", "ich", "mi", "mnie", "nam", "nas", "wam", "was", "cię", "się", "mój", "moja",
                "moje", "swój", "nasz", "nasza", "już", "jeszcze", "nawet", "tylko", "proszę");
    }
}
