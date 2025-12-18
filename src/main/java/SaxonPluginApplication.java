import net.sf.saxon.s9api.*;

import javax.xml.transform.stream.StreamSource;
import java.io.File;

public class SaxonPluginApplication {

    public static void main(String[] args) {
        try {
            // Create processor with extension registered
            Processor processor = SaxonConfig.createProcessor();

            // Compile XSLT
            XsltCompiler compiler = processor.newXsltCompiler();
            XsltExecutable stylesheet = compiler.compile(new StreamSource(new File("src/main/resources/transform.xsl")));

            // Create transformer
            XsltTransformer transformer = stylesheet.load();

            // Set input
            transformer.setSource(new StreamSource(new File("src/main/resources/input-example.xml")));

            // Set output
            Serializer out = processor.newSerializer(new File("output.xml"));
            out.setOutputProperty(Serializer.Property.METHOD, "xml");
            out.setOutputProperty(Serializer.Property.INDENT, "yes");
            transformer.setDestination(out);

            // Execute transformation
            transformer.transform();

            System.out.println("Transformation complete! Check output.xml");

        } catch (SaxonApiException e) {
            e.printStackTrace();
        }
    }
}
