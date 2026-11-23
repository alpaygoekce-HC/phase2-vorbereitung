package de.haegerconsulting.joshuanoahfeld.onlineshop.export.exporter;

import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * An order exporter for JSON.
 */
@Component
@Profile("json")
public final class JsonOrderExporter extends JacksonOrderExporter {

    /**
     * Creates an instance of an {@code JsonOrderExporter} class.
     *
     * @param mapper the value for the {@code mapper} component
     */
    public JsonOrderExporter(final JsonMapper mapper) {
        super(mapper);
    }

    /**
     * The file extension for JSON.
     *
     * @return json
     */
    @Override
    public String fileExtension() {
        return "json";
    }
}
