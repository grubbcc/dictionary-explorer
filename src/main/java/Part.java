import org.apache.commons.lang3.EnumUtils;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.ArrayList;

/**
 *
 */
class Part extends DictionaryElement {

    final String type;
    final ArrayList<Word> variants = new ArrayList<>();
    final ArrayList<Inflection> inflections = new ArrayList<>();
    final Word headword;

    /**
     *
     */
    Part(Element partElement, String type, Element keyElement) {
        super(keyElement);
        String keyword = keyElement.getTextContent();
        this.type = partElement.getAttribute("type");

        if (type.equals(POS.n.name())) {
            this.headword = new Noun(keyword, partElement);
        } else if (isVerbType(type)) {
            this.headword = new Verb(keyword, partElement);
        } else {
            this.headword = new Word(keyword, type, partElement);
        }

        /* Variants of part */
        NodeList partVars = partElement.getElementsByTagName("var");
        for (int v = 0; v < partVars.getLength(); v++) {
            Element varElement = (Element) partVars.item(v);
            if (type.equals(POS.n.name())) {
                variants.add(new Noun(varElement.getTextContent(), varElement));
            } else if (isVerbType(type)) {
                variants.add(new Verb(varElement.getTextContent(), varElement));
            } else {
                variants.add(new Word(varElement.getTextContent(), type, varElement));
            }
        }
    }

    /**
     *
     */
    final String getType() {
        return type;
    }

    /**
     *
     */
    ArrayList<Word> getScrabbleWords(boolean infer) {
        ArrayList<Word> allWords = new ArrayList<>();

        if (isNonwordType() || isExpurgated() || !isEnglish())
            return allWords;

        allWords.addAll(headword.getScrabbleWords(infer).stream().filter(Word::isScrabbleValid).toList());

        for (Word var : variants) {
            allWords.addAll(var.getScrabbleWords(infer).stream().filter(Word::isScrabbleValid).toList());
        }

        return allWords;
    }

    /**
     *
     */
    final protected boolean isScrabbleValid() {
        return isWordType() && isEnglish() && !isExpurgated();
    }

    /**
     *
     */
    final protected boolean isWordType() {
        return isWordType(type);
    }

    /**
     *
     */
    final protected boolean isNonwordType() {
        return isNonWordType(type);
    }

    /**
     *
     */
    static protected boolean isNonWordType(String type) {
        return EnumUtils.isValidEnum(NONWORD.class, type);
    }

    /**
     *
     */
    private boolean isVerbType() {
        return isVerbType(type);
    }

    /**
     *
     */
    static protected boolean isVerbType(String type) {
        return EnumUtils.isValidEnum(VERB_TYPE.class, type);
    }

    /**
     *
     */
    static protected boolean isWordType(String type) {
        return EnumUtils.isValidEnum(POS.class, type);
    }

    /**
     *
     */
    @Override
    public String toString() {
        StringBuilder output = new StringBuilder(headword.toString() + "\t");

        if(headword instanceof Noun noun) {
            for (Inflection i : noun.getInflections(true)) {
                output.append("\t").append(i).append(i.inferred ? "*" : "");
            }
        } else if(headword instanceof Verb verb) {
            for (Inflection i : verb.getInflections(true)) {
                output.append("\t").append(i).append(i.inferred ? "*" : "");
            }
        } else {
            for (Inflection i : headword.getInflections(true)) {
                output.append("\t").append(i).append(i.inferred ? "*" : "");
            }
        }

        for (Word var : variants) {
            StringBuilder variantString = new StringBuilder(var + "\tvar of " + headword.letters);
            if (var instanceof Noun noun) {
                for (Inflection i : noun.getInflections(true)) {
                    variantString.append("\t").append(i).append(i.inferred ? "*" : "");
                }
            } else if (var instanceof Verb verb) {
                for (Inflection i : verb.getInflections(true)) {
                    variantString.append("\t").append(i).append(i.inferred ? "*" : "");
                }
            } else {
                for (Inflection i : var.getInflections(true)) {
                    variantString.append("\t").append(i).append(i.inferred ? "*" : "");
                }
            }

            output.append("\n").append(variantString);
        }

        return output.toString();
    }
}