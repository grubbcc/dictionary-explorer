import org.w3c.dom.Element;

abstract class DictionaryElement {

    final protected String content;
    final protected String context;
    final protected String language;
    final protected String pronunciation;

    /**
     *
     */
    DictionaryElement(Element e) {
        this.content = e.getTextContent();
        this.context = e.getAttribute("con");
        this.language = e.getAttribute("lang");
        this.pronunciation = e.getAttribute("pron");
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
}