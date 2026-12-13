import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.*;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Objects;

/**
 *
 */
public class XMLParser {

    static {
        FileOutputStream fos2 = new FileOutputStream(FileDescriptor.out);
        PrintStream ps2 = new PrintStream(fos2, true, StandardCharsets.UTF_8);
        System.setOut(ps2);
    }


    static final String inputFile = "mw8";
    static final String outputFile = "new-mw.txt";
    static final String xsdFile = "mw.xsd";


    public static void main(String[] args) throws IOException, URISyntaxException {

        File dictFile = new File(Objects.requireNonNull(XMLParser.class.getResource("dict/" + XMLParser.inputFile + ".xml")).toURI());
        File schemaFile = new File(Objects.requireNonNull(XMLParser.class.getResource("dict/" + XMLParser.xsdFile)).toURI());

        validateXML(dictFile, schemaFile);

        ArrayList<Entry> entryList = parseXML(dictFile);

        //   printResults(entryList, true);
        //exportResults(entryList, new FileOutputStream(outputFile), false);
        exportWordList(entryList, new FileOutputStream(outputFile), true);
    }


    /**
     * Iterates through the XML file and converts each <entry> element into a corresponding Object.
     *
     * @param dictFile The file containing the dictionary data.
     * @return A list of Entries in the order in which they were added.
     */
    private static ArrayList<Entry> parseXML(File dictFile) {
        ArrayList<Entry> entryList = new ArrayList<>();

        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(dictFile);
            doc.getDocumentElement().normalize();

            NodeList entries = doc.getElementsByTagName("entry");

            //loop through entries
            for (int e = 0; e < entries.getLength(); e++) {

                if (entries.item(e).getNodeType() == Node.ELEMENT_NODE) {
                    try {
                        entryList.add(new Entry((Element) entries.item(e)));
                    } catch (Exception ex) {
                        System.out.println(ex.getMessage());
                        System.out.println(entryList.getLast());
                        throw new RuntimeException();
                    }
                }
            }

        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new RuntimeException(e);
        }
        return entryList;
    }

    /**
     * Determines whether the dictionary file is formatted correctly according to the provided schema.
     *
     * @param dictFile   The dictionary-containing XML file to be validated.
     * @param schemaFile File containing the schema against which to compare the dictionary file.
     */
    static void validateXML(File dictFile, File schemaFile) {
        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Source dict = new StreamSource(dictFile);
        try {
            Schema schema = schemaFactory.newSchema(schemaFile);
            Validator validator = schema.newValidator();
            validator.validate(dict);
            System.out.println(dict.getSystemId() + " is valid");
        } catch (IOException ioe) {
            System.out.println(ioe.getMessage());
        } catch (SAXException se) {
            System.out.println(dictFile.getName() + " encountered an error:\n" + se);
        }
    }


    /**
     * Filters the list of Entries and displays the results to the console.
     *
     * @param entryList A list of Entries containing dictionary data.
     */
    private static void printResults(ArrayList<Entry> entryList, boolean infer) {
//        Trie nwl = new Trie("NWL23");
//        Trie csw = new Trie("CSW24");
        ArrayList<Word> words = new ArrayList<>();
        for (Entry entry : entryList) {
            words.addAll(entry.getScrabbleWords(infer));
        }
        for (int i = 0; i < words.size(); i++) {
            System.out.println((i + 1) + ".\t" + words.get(i));
        }
        System.out.println("------------------------------------------------------");
        for (Entry entry : entryList) {
            System.out.println(entry);
        }
    }


    private static void exportWordList(ArrayList<Entry> entryList, OutputStream output, boolean infer) {
        Trie nwl = new Trie("NWL23");
        Trie csw = new Trie("CSW24");

        LinkedHashSet<Word> words = new LinkedHashSet<>();
        boolean newWord = false;
        for(Entry entry : entryList) {

            words.addAll(entry.getScrabbleWords(infer));
        }
        try (PrintWriter pw = new PrintWriter(output)) {
            for (Word word : words) {
                pw.println(word.toString());

            }
        }
    }

    /**
     * Filters the list of Entries and saves the results to the named file
     *
     * @param entryList A list of Entries containing dictionary data.
     * @param output    The name of the output file
     * @param infer     Whether
     */
    private static void exportResults(ArrayList<Entry> entryList, OutputStream output, boolean infer) throws FileNotFoundException {
        Trie nwl = new Trie("NWL23");
        //    Trie csw = new Trie("CSW24");

        try (PrintWriter pw = new PrintWriter(output)) {

            for (Entry entry : entryList) {

                String data = entry.getWordlistData(nwl, infer);
                if (!data.isBlank())
                    pw.println(data);
            }

        }
        if (output instanceof FileOutputStream)
            System.out.println("Results saved to file: " + outputFile);
    }



    /**
     *
     */
    void lookUp(String query) {

    }

}
