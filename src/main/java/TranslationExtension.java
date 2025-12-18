import net.sf.saxon.expr.XPathContext;
import net.sf.saxon.lib.ExtensionFunctionCall;
import net.sf.saxon.lib.ExtensionFunctionDefinition;
import net.sf.saxon.om.Sequence;
import net.sf.saxon.om.StructuredQName;
import net.sf.saxon.trans.XPathException;
import net.sf.saxon.value.SequenceType;
import net.sf.saxon.value.StringValue;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class TranslationExtension extends ExtensionFunctionDefinition {

    private static Map<String, String> translationCache = new HashMap<>();
    private static boolean translationsLoaded = false;

    @Override
    public StructuredQName getFunctionQName() {
        return new StructuredQName("custom", "http://telus.com/saxon/extensions", "translate-term");
    }

    @Override
    public SequenceType[] getArgumentTypes() {
        return new SequenceType[]{SequenceType.SINGLE_STRING};
    }

    @Override
    public SequenceType getResultType(SequenceType[] suppliedArgumentTypes) {
        return SequenceType.SINGLE_STRING;
    }

    @Override
    public ExtensionFunctionCall makeCallExpression() {
        return new ExtensionFunctionCall() {
            @Override
            public Sequence call(XPathContext context, Sequence[] arguments) throws XPathException {
                String inputTerm = arguments[0].head().getStringValue();

                if (!translationsLoaded) {
                    loadTranslations();
                }

                String translated = translationCache.getOrDefault(inputTerm.toLowerCase(), inputTerm);
                return StringValue.makeStringValue(translated);
            }
        };
    }

    private static void loadTranslations() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File("src/main/resources/translations.xml"));

            XPathFactory xPathFactory = XPathFactory.newInstance();
            XPath xpath = xPathFactory.newXPath();

            NodeList sourceNodes = (NodeList) xpath.evaluate("//term/source", doc, XPathConstants.NODESET);
            NodeList targetNodes = (NodeList) xpath.evaluate("//term/target", doc, XPathConstants.NODESET);

            for (int i = 0; i < sourceNodes.getLength(); i++) {
                String source = sourceNodes.item(i).getTextContent().toLowerCase();
                String target = targetNodes.item(i).getTextContent();
                translationCache.put(source, target);
            }

            translationsLoaded = true;
        } catch (Exception e) {
            System.err.println("Error loading translations: " + e.getMessage());
        }
    }
}
