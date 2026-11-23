package de.haegerconsulting.joshuanoahfeld.onlineshop.export.exporter;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * An order exporter for XML.
 */
@Component
@Profile("xml")
public final class XmlOrderExporter extends JacksonOrderExporter {

    /**
     * Creates an instance of an {@code XmlOrderExporter} class.
     *
     * @param mapper the value for the {@code mapper} component
     */
    public XmlOrderExporter(final XmlMapper mapper) {
        super(mapper);
    }

    /**
     * Returns the file extension for XML.
     *
     * @return xml
     */
    @Override
    public String fileExtension() {
        return "xml";
    }
}
