import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.StringJoiner;

class Entry extends DictionaryElement {

    private String name;
    private ArrayList<String> keywords = new ArrayList<>();
    private final ArrayList<Part> parts = new ArrayList<>();
    private final ArrayList<Word> variants = new ArrayList<>();
    private final ArrayList<Word> runons = new ArrayList<>();

    private final String comment;

    /**
     *
     */
    Entry(Element entryElement) {
        super(entryElement);
        NodeList keywords = entryElement.getElementsByTagName("key");

        for (int k = 0; k < keywords.getLength(); k++) {
            this.keywords.add(keywords.item(k).getTextContent());
        }

        name = keywords.item(0).getTextContent();

        /* Parts of speech */
        NodeList parts = entryElement.getElementsByTagName("part");
        for (int p = 0; p < parts.getLength(); p++) {

            Element partElement = (Element) parts.item(p);

            /* types */
            String types = partElement.getAttribute("type");
            for (String type : types.split(", ")) {

                /* headwords */
                for (int k = 0; k < keywords.getLength(); k++) {
                    this.parts.add(new Part(partElement, type, (Element) keywords.item(k)));
                }
            }
        }

        /* Variants of headword */
        NodeList vars = entryElement.getElementsByTagName("var");
        for (int v = 0; v < vars.getLength(); v++) {
            Element varElement = (Element) vars.item(v);

            //Variants of parts are handled elsewhere
            if (!varElement.getParentNode().equals(entryElement)) continue;

            for (Part p : getParts()) {
                variants.add(new Word(varElement.getTextContent(), p.getType(), varElement));
            }
        }

        /* Run-ons */
        NodeList runons = entryElement.getElementsByTagName("runon");
        for (int r = 0; r < runons.getLength(); r++) {
            Element runonElement = (Element) runons.item(r);
            String types = runonElement.getAttribute("type");
            for (String type : types.split(", ")) {
                if (type.equals(POS.n.name())) {
                    this.runons.add(new Noun(runonElement.getTextContent(), runonElement));
                } else if (Part.isVerbType(type)) {
                    this.runons.add(new Verb(runonElement.getTextContent(), runonElement));
                } else {
                    this.runons.add(new Word(runonElement.getTextContent(), type, runonElement));
                }
            }
        }

        this.comment = entryElement.getAttribute("comment");
    }

    /**
     *
     */
    ArrayList<Word> getScrabbleWords(boolean infer) {
        ArrayList<Word> allWords = new ArrayList<>();

        if (isExpurgated() || !isEnglish()) return allWords;

        for (Part p : parts) {
            allWords.addAll(p.getScrabbleWords(infer).stream().filter(Word::isScrabbleValid).toList());
        }
        for (Word r : runons) {
            allWords.addAll(r.getScrabbleWords(infer).stream().filter(Word::isScrabbleValid).toList());
        }
        for (Word v : variants) {
            allWords.addAll(v.getScrabbleWords(infer).stream().filter(Word::isScrabbleValid).toList());
        }
        return allWords;
    }

    /**
     *
     */
    String getWordlistData(Trie trie, boolean infer) {

        StringJoiner data = new StringJoiner("\n");

        if (isEnglish() && !isExpurgated()) {
            /* parts */
            for (Part p : parts) {
                if (p.isScrabbleValid()) {
                    StringJoiner inflectionString = new StringJoiner(", ");
                    boolean addInflections = false;
                    for (Inflection inf : p.headword.getInflections(infer)) {
                        if (inf.isScrabbleValid() && !trie.contains(inf.standardize())) {
                            inflectionString.add(inf.toString());
                            addInflections = true;
                        } else {
                            inflectionString.add(inf.letters);
                        }
                    }
                    boolean addHeadword = p.headword.isScrabbleValid() && !trie.contains(p.headword.standardize());

                    if (addInflections && !addHeadword) {
                        data.add(inflectionString + "\tinf\tinf of " + p.content + " " + p.type);
                    } else if (addHeadword) {
                        data.add(p.headword + "\t" + p.type + "\t\t" + inflectionString);
                    }

                    /* variants */
                    for(Word v : p.variants) {
                        inflectionString = new StringJoiner(", ");
                        addInflections = false;
                        for (Inflection inf : v.getInflections(infer)) {
                            if (inf.isScrabbleValid() && !trie.contains(inf.standardize())) {
                                inflectionString.add(inf.toString());
                                addInflections = true;
                            } else {
                                inflectionString.add(inf.letters);
                            }
                        }
                        boolean addVariant = v.isScrabbleValid() && !trie.contains(v.standardize());
                        if(addInflections && !addVariant) {
                            data.add(inflectionString + "\tinf\tinf of " + v.content + " " + v.type);
                        }
                        else if (addVariant) {
                            data.add(v + "\t" + p.type + "\t" + "var of " + p.content + " " + v.type + "\t" + inflectionString);
                        }
                    }
                }
            }

            /* runons */
            for (Word r : runons) {
                if (r.isEnglish() && !r.isExpurgated()) {
                    StringBuilder runonString = new StringBuilder();
                    boolean addInflections = false;
                    StringJoiner inflectionString = new StringJoiner(", ");
                    for (Inflection inf : r.getInflections(infer)) {
                        if (inf.isScrabbleValid() && !trie.contains(inf.standardize())) {
                            inflectionString.add(inf.toString());
                            addInflections = true;
                        } else {
                            inflectionString.add(inf.letters);
                        }

                    }
                    boolean addRunon = r.isScrabbleValid() && !trie.contains(r.standardize());

                    if (addInflections && !addRunon) {
                        String context = "inf of " + r.letters;
                        runonString.append(inflectionString).append("\tinf\t").append(context);

                    } else if (addRunon) {
                        String context = "runon of " + name;
                        runonString.append(r).append("\t").append(r.type).append("\t").append(context).append("\t").append(inflectionString);
                    }
                    if (addRunon || addInflections)
                        data.add(runonString);
                }
            }
//            for (Word v : variants) {
//                StringJoiner inflectionString = new StringJoiner(", ");
//                for (Inflection inf : v.getInflections(true))
//                    inflectionString.add(inf.toString());
//                data.add(v.letters + "\t" + v.type + "\t" + "var of " + name + "\t" + inflectionString);
//            }
        }
        return data.toString();

    }


    /**
     *
     */
    ArrayList<Part> getParts() {
        return parts;
    }

    /**
     *
     */
    @Override
    public String toString() {
        StringJoiner output = new StringJoiner("\n");
        for (Part part : parts)
            output.add(part.toString());

        for (Word runon : runons) {
            ArrayList<Word> runonWords = runon.getScrabbleWords(true);

            StringBuilder runonString = new StringBuilder(runon + "\trunon of " + name);
            for (Word word : runonWords) {
                if (word instanceof Inflection inf) {
                    runonString.append("\t").append(inf).append(inf.inferred ? "*" : "");
                }
            }
            output.add("\t").add(runonString);
        }
        return output.toString();
    }


}
