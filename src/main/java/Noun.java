import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.ArrayList;


class Noun extends Word {

    private boolean suppressInference;

    Noun(String content, Element wordElement) {
        super(content, "n", wordElement);
        NodeList pluralElements = wordElement.getElementsByTagName("pl");

        /* plural elements */
        for (int p = 0; p < pluralElements.getLength(); p++) {
            Element plural = (Element) pluralElements.item(p);
            String pluralString = plural.getTextContent();
            if(!pluralString.isBlank()) {
                inflections.add(new Inflection(getInflectionString(letters, pluralString), "pl", plural));
            }
        }

        /* plural attributes*/
        String plAttributes = wordElement.getAttribute("pl");
        for (String plural : plAttributes.split(", ")) {
            if (!plural.isBlank()) {
                inflections.add(new Inflection(getInflectionString(letters, plural), "pl"));
            }
        }

        if(inflections.isEmpty() && (wordElement.getElementsByTagName("pl").getLength() > 0 || wordElement.hasAttribute("pl"))) {
            //placeholder found
            System.out.println("Warning: no plural for " + content);
            suppressInference = true;
        }

    }


    /**
     *
     */
    protected final ArrayList<Inflection> inferInflections() {
        ArrayList<Inflection> plurals = new ArrayList<>();
        if(suppressInference) return plurals;
        if (letters.matches(".*s|.*x|.+z|.+j|.+sh|.+ch")) {
            plurals.add(new Inflection(letters + "es", "pl"));
        } else if (letters.matches(".*[bcdfghjklmnpqrstvxz]y"))
            plurals.add(new Inflection(letters.substring(0, letters.length() - 1) + "ies", "pl"));
        else
            plurals.add(new Inflection(letters + "s", "pl"));
        return plurals;
    }

}
