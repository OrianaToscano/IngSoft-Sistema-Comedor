package ar.uba.fi.ingsoft1.buffet.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@OpenAPIDefinition(
        info = @Info(title = "Buffet App Backend")
)
@Component
public class OpenApiConfiguration {

    @Bean
    public OpenApiCustomizer customerGlobalHeaderOpenApiCustomizer() {
        return openApi -> {
            var tags = new HashSet<String>();

            // Just collect tags, no security configuration
            for (var entry: openApi.getPaths().entrySet()) {
                for (var operation: entry.getValue().readOperations()) {
                    tags.addAll(operation.getTags());
                }
            }

            openApi.setTags(tags.stream()
                    .sorted()
                    .map(name -> new Tag().name(name))
                    .toList());
        };
    }
}