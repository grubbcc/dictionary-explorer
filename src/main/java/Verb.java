import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.Collections;

class Verb extends Word {

    private final ArrayList<Inflection> present = new ArrayList<>();

    private boolean suppressPresentTenseInference = false;
    private boolean suppressInflectionInference = false;

    Verb(String content, Element wordElement) {
        super(content, "vb", wordElement);

        NodeList pres = wordElement.getElementsByTagName("pres");

        /* present tense elements */
        for (int p = 0; p < pres.getLength(); p++) {
            Element ps = (Element) pres.item(p);
            String inflectionString = ps.getTextContent();
            if(!inflectionString.isBlank()) {
                present.add(new Inflection(getInflectionString(letters, ps.getTextContent()), "pres", ps));
            }
        }

        /* present tense attributes */
        if (pres.getLength() == 0) {
            String pr = wordElement.getAttribute("pres");
            for (String p : pr.split(", ")) {
                if (!p.isBlank())
                    present.add(new Inflection(getInflectionString(letters, p), "pres"));
            }
        }


        /* inflection elements */
        NodeList infNodes = wordElement.getElementsByTagName("inf");
        for (int i = 0; i < infNodes.getLength(); i++) {
            Element infElement = (Element) infNodes.item(i);
            String inflectionString = infElement.getTextContent();
            if(!inflectionString.isBlank()) {
                inflections.add(new Inflection(getInflectionString(letters, infElement.getTextContent()), "inf", infElement));
            }
        }

        /* inflection attributes */
        String infAttributes = wordElement.getAttribute("inf");
        for (String i : infAttributes.split(", ")) {
            if (!i.isBlank()) {
                inflections.add(new Inflection(getInflectionString(letters, i), "inf"));
            }
        }


        /*
         * Inflection elements deliberately left empty indicate that the inflection
         * is unknown and should not be inferred
         */
        if(present.isEmpty() && (wordElement.getElementsByTagName("pres").getLength() > 0 || wordElement.hasAttribute("pres"))) {
            //placeholder found
            System.out.println("Warning: no present tense for " + content);
            suppressPresentTenseInference = true;
        }
        if(inflections.isEmpty() && (wordElement.getElementsByTagName("inf").getLength() > 0 || wordElement.hasAttribute("inf"))) {
            //placeholder found
            System.out.println("Warning: no past tense or present participle for " + content);
            suppressInflectionInference = true;
        }
    }


    /**
     *
     */
    @Override
    protected ArrayList<Word> getScrabbleWords(boolean infer) {

        ArrayList<Word> allWords = new ArrayList<>();
        if (isScrabbleValid())
            allWords.add(this);
        allWords.addAll(inflections.stream().filter(Word::isScrabbleValid).toList());
        allWords.addAll(present.stream().filter(Word::isScrabbleValid).toList());
        if (inflections.isEmpty() && infer) {
            allWords.addAll(inferInflections().stream().filter(Word::isScrabbleValid).toList());
        }
        if (present.isEmpty() && infer)
            allWords.addAll(inferPresentTense().stream().filter(Word::isScrabbleValid).toList());
        return allWords;
    }

    /**
     *
     */
    @Override
    ArrayList<Inflection> getInflections(boolean infer) {
        ArrayList<Inflection> allInflections = new ArrayList<>();
        if(!suppressInflectionInference) {
            allInflections.addAll(inflections.stream().filter(Word::isScrabbleValid).toList());
            if (inflections.isEmpty() && infer) {
                allInflections.addAll(inferInflections().stream().filter(Word::isScrabbleValid).toList());
            }
        }
        if(!suppressPresentTenseInference) {
            allInflections.addAll(present.stream().filter(Word::isScrabbleValid).toList());

            if (present.isEmpty() && infer)
                allInflections.addAll(inferPresentTense().stream().filter(Word::isScrabbleValid).toList());
        }

        return allInflections;
    }

    /**
     *
     */
    @Override
    ArrayList<Inflection> inferInflections() {
        String pastTense;
        String presentParticiple;
        if (letters.matches(".*[bcdfghjklmnpqrstvxz]y")) {
            pastTense = letters.substring(0, letters.length() - 1) + "ied";
            presentParticiple = letters + "ing";
        } else if (letters.endsWith("ee")) {
            pastTense = letters + "d";
            presentParticiple = letters + "ing";
        } else if (letters.endsWith("e")) {
            pastTense = letters + "d";
            presentParticiple = letters.substring(0, letters.length() - 1) + "ing";
        } else {
            pastTense = letters + "ed";
            presentParticiple = letters + "ing";
        }

        ArrayList<Inflection> inflections = new ArrayList<>();
        inflections.add(new Inflection(pastTense, "past"));
        inflections.add(new Inflection(presentParticiple, "past"));

        return inflections;
    }

    /**
     *
     */
    protected ArrayList<Inflection> inferPresentTense() {
        String present;

        if (letters.matches(".*s|.*x|.+z|.+j|.+sh|.+ch"))
            present = letters + "es";

        else if (letters.matches(".*[bcdfghjklmnpqrstvxz]y"))
            present = letters.substring(0, letters.length() - 1) + "ies";

        else
            present = letters + "s";

        return new ArrayList<>(Collections.singletonList(new Inflection(present, "pres")));
    }


}
