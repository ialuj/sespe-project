package mz.gov.sespe.agent.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import mz.gov.sespe.agent.config.AppProperties;
import mz.gov.sespe.agent.model.*;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SchemaLoaderService {

    private final SchemaFile schemaFile;
    private final SemanticFile semantic;
    private final RulesFile rules;
    private final List<ExampleDef> examples;

    public SchemaLoaderService(AppProperties props, ResourceLoader loader) throws IOException {
        ObjectMapper yaml = new ObjectMapper(new YAMLFactory());
        this.schemaFile = read(yaml, loader, props.getSchemaPath(), SchemaFile.class);
        this.semantic   = read(yaml, loader, props.getSemanticPath(), SemanticFile.class);
        this.rules      = read(yaml, loader, props.getRulesPath(), RulesFile.class);
        this.examples   = read(yaml, loader, props.getExamplesPath(), ExamplesFile.class).getExamples();
    }

    private <T> T read(ObjectMapper yaml, ResourceLoader loader, String path, Class<T> type) throws IOException {
        Resource r = loader.getResource(path);
        try (InputStream is = r.getInputStream()) {
            return yaml.readValue(is, type);
        }
    }

    public Map<String, TableDef> tables() {
        Map<String, TableDef> map = new LinkedHashMap<>();
        for (TableDef t : schemaFile.getTables()) map.put(t.getName(), t);
        return map;
    }

    public String dialect()      { return schemaFile.getDialect(); }
    public String schemaPrefix() { return schemaFile.getSchema(); }
    public List<ExampleDef> examples() { return examples; }

    public String fullContext() {
        StringBuilder sb = new StringBuilder();
        sb.append("## SCHEMA (dialect=").append(dialect())
          .append(", schema=").append(schemaPrefix()).append(")\n\n");
        for (TableDef t : schemaFile.getTables()) sb.append(t.toDdlCompact()).append("\n");

        if (!semantic.getSynonyms().isEmpty()) {
            sb.append("## GLOSSÁRIO DE NEGÓCIO (termo → entidade/coluna)\n");
            semantic.getSynonyms().forEach((k, v) -> sb.append("- '").append(k).append("' → ").append(v).append("\n"));
        }
        if (!rules.getRules().isEmpty()) {
            sb.append("\n## REGRAS DE NEGÓCIO\n");
            rules.getRules().forEach(r -> sb.append("- ").append(r).append("\n"));
        }
        return sb.toString();
    }
}