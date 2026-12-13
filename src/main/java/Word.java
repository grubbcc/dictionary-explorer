import org.apache.commons.lang3.EnumUtils;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.ArrayList;

public class Word {

    /**
     * These are characters found in at least one headword that by themselves disqualify a word from inclusion.
     * (The entry may still have variants or run-ons that are acceptable.)
     */
    static final String forbiddenChars = "-◆'.,/0-9\\[A-Z]ÅÄÁÆČÇĎÉæñ";

    /**
     * These are characters that are not part of the word per se, but appear in headwords in order to carry
     * information about the word such as divisions in entries, stress indicators, or numbering of homonyms.
     * They are removed when generating Scrabble lists.
     */
    static final String controlChars = "·′¹²³⁴⁵⁶⁷⁸⁹⁰";

    /**
     * These characters appear in at least one headword and are considered variants (typically of non-English origin)
     * of ordinary letters (i.e. a-z). If a word contains one of these letters it will be replaced with its standard
     * English equivalent when generating Scrabble lists.
     */
    static final String allowedChars = "a-záàâäãăçćèéêëęğïíıöôóřșšşśțü";

    /**
     *
     */


    final String content;
    final String letters;
    final String context;
    final String grammar;
    final String language;
    final String type;
    ArrayList<Inflection> inflections = new ArrayList<>();

    /**
     *
     */
    Word(String content, String type, Element wordElement) {
        this.content = content;
        this.context = wordElement.getAttribute("con");
        this.language = wordElement.getAttribute("lang");
        this.grammar = wordElement.getAttribute("gram");
        this.letters = content.replaceAll("[" + controlChars + "]", "").trim();
        this.type = type;

        if (this instanceof Inflection || this instanceof Noun || this instanceof Verb) return;

        /**
         * Empty <pl> tags or pl="" attributes should prevent automatic inference
         */

        /* inflection elements */
        NodeList infNodes = wordElement.getElementsByTagName("inf");
        for (int p = 0; p < infNodes.getLength(); p++) {
            Element inflection = (Element) infNodes.item(p);
            if(!inflection.getTextContent().isBlank()) {
                inflections.add(
                        new Inflection(
                                getInflectionString(letters, inflection.getTextContent()), "inf", inflection
                        )
                );
            }
        }

        /* inflection attributes */
        String infAttribute = wordElement.getAttribute("inf");
        for (String inf : infAttribute.split(", ")) {
            if (!inf.isBlank()) {
                inflections.add(
                        new Inflection(
                                getInflectionString(letters, inf), "inf", wordElement
                        )
                );
            }
        }


    }

    /// probably not necessary
    protected Word(String content, String type) {
        this.content = content;
        this.context = "";
        this.language = "";
        this.grammar = "";
        this.letters = content.replaceAll("[" + controlChars + "]", "").trim();
        this.type = type;
    }

    /**
     *
     */
    String getInflectionString(String letters, String i) {

        if (i.trim().startsWith("·")) {
            i = i.replaceAll("·", "").trim();
            return letters.substring(0, letters.lastIndexOf(i.charAt(0))) + i;
        } else {
            return i.replaceAll("·", "").trim();
        }
    }


    @Override
    public String toString() {
        if (isExpurgated() || !isEnglish() || !isScrabbleValid()) return "";
        if (!EnumUtils.isValidEnum(POS.class, type)) return "";
        return standardize(letters);
    }

    /**
     *
     */
    ArrayList<Inflection> getInflections(boolean infer) {
        ArrayList<Inflection> results = new ArrayList<>();
        if (inflections.isEmpty() && infer)
            results.addAll(inferInflections());
        else
            results.addAll(inflections);
        return results;
    }

    /**
     * By default, returns an empty ArrayList
     */
    ArrayList<Inflection> inferInflections() {
        return new ArrayList<>();
    }

    /**
     *
     */
    protected ArrayList<Word> getScrabbleWords(boolean infer) {
        ArrayList<Word> allWords = new ArrayList<>();

        if (isExpurgated() || !isEnglish()) return allWords;

        if (isScrabbleValid())
            allWords.add(this);

        allWords.addAll(getInflections(infer));

        return allWords;
    }

    final protected boolean isExpurgated() {
        return context.contains("slur");
    }

    final protected boolean isEnglish() {
        return language.equals("English") || language.isEmpty();
    }

    final protected boolean isForeign() {
        return !language.isEmpty();
    }

    String standardize() {
        return standardize(letters);
    }

    /**
     * Replaces diacritics with the corresponding tile in the standard English Scrabble set.
     * Converts to uppercase.
     * Removes extraneous whitespace.
     *
     * @param letters A dictionary headword, inflection, variant, or run-on.
     */
    static String standardize(String letters) {
        return letters
                .replaceAll("[" + controlChars + "]", "")
                .replaceAll("[áàâäãă]", "a")
                .replaceAll("[çć]", "c")
                .replaceAll("[èéêëę]", "e")
                .replaceAll("ğ", "g")
                .replaceAll("[ïíı]", "i")
                .replaceAll("ñ", "n")
                .replaceAll("[öôó]", "o")
                .replaceAll("ř", "r")
                .replaceAll("[șšşś]", "s")
                .replaceAll("ț", "t")
                .replaceAll("ü", "u")
                .toUpperCase().trim();
    }

    /**
     * Checks if the word
     * · has a valid part of speech
     * · consists entirely of lowercase tiles in the standard Scrabble set (or equivalents thereof)
     * · is not marked as expurgated or foreign
     */
    protected boolean isScrabbleValid() {
        if (!EnumUtils.isValidEnum(POS.class, type)) return false;
        if (isExpurgated() || isForeign()) return false;
        return letters.matches("[" + allowedChars + controlChars + "]+")
                && letters.replaceAll(controlChars, "").length() >= 2;
    }

}
