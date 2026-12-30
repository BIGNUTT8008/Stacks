package library;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.config.annotation.*;

@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
public class Application implements WebMvcConfigurer {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    // Check JSON types before conversion can hide mistakes from Bean Validation.
    @Bean
    Jackson2ObjectMapperBuilderCustomizer requestTypes() {
        return builder -> {
            builder.postConfigurer(mapper -> {
                mapper.coercionConfigFor(String.class)
                    .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail);
                mapper.coercionConfigFor(Boolean.class)
                    .setCoercion(CoercionInputShape.String, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail);
                // Only IDs are Long. The Angular year input can send digits as text.
                mapper.coercionConfigFor(Long.class)
                    .setCoercion(CoercionInputShape.String, CoercionAction.Fail);
            });
            builder.deserializerByType(LocalDate.class, new JsonDeserializer<LocalDate>() {
                @Override
                public LocalDate deserialize(JsonParser parser, DeserializationContext context) throws IOException {
                    if (!parser.hasToken(JsonToken.VALUE_STRING))
                        return context.reportInputMismatch(LocalDate.class, "Expected a date string.");
                    try {
                        return LocalDate.parse(parser.getText());
                    } catch (DateTimeParseException e) {
                        return context.reportInputMismatch(LocalDate.class, "Use a valid date in YYYY-MM-DD format.");
                    }
                }
            });
        };
    }

    @Override public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOrigins("http://localhost:4200","http://127.0.0.1:4200")
            .allowedMethods("GET","POST","PUT","DELETE","OPTIONS");
    }
}
