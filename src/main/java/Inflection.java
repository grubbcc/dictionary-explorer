import org.w3c.dom.Element;

class Inflection extends Word {

    final boolean inferred;

    Inflection(String content, String type, Element element) {
        super(content, type, element);
        this.inferred = false;
    }


    Inflection(String content, String type) {
        super(content, type);
        this.inferred = true;
    }

    @Override
    public String toString() {
        return standardize(letters) + (inferred ? "*" : "");
    }
}
