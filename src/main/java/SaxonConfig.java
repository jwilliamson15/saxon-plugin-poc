import net.sf.saxon.Configuration;
import net.sf.saxon.s9api.Processor;

public class SaxonConfig {

    public static Processor createProcessor() {
        Processor processor = new Processor(false);
        Configuration config = processor.getUnderlyingConfiguration();

        // Register the extension function
        config.registerExtensionFunction(new TranslationExtension());

        return processor;
    }
}
