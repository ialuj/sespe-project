package mz.gov.sespe.agent.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import mz.gov.sespe.agent.config.AppProperties;
import mz.gov.sespe.agent.dto.GenerateResponse;
import mz.gov.sespe.agent.model.IntentType;

@Service
public class SespeAgentService {

    private final SchemaLoaderService loader;
    private final PromptBuilderService promptBuilder;
    private final LlmClient llm;
    private final SqlValidatorService validator;
    private final AppProperties props;
    private final String context;
    
    private static final org.slf4j.Logger log = 
    	    LoggerFactory.getLogger(SespeAgentService.class);

    public SespeAgentService(SchemaLoaderService loader, PromptBuilderService promptBuilder,
                             LlmClient llm, SqlValidatorService validator, AppProperties props) {
        this.loader = loader;
        this.promptBuilder = promptBuilder;
        this.llm = llm;
        this.validator = validator;
        this.props = props;
        this.context = loader.fullContext();
        log.info("Agente SESPE inicializado: {} tabelas, dialect={}, prefix={}",
                loader.tables().size(), loader.dialect(), loader.schemaPrefix());
    }

    public GenerateResponse generate(String question, int maxRetries) {
        IntentType intent = IntentType.classify(question);
        log.info("Intenção classificada: {}", intent);

        List<Map<String, String>> messages = promptBuilder.buildMessages(
                question, context, intent, loader.examples(), props.getSchemaPrefix(), 3);

        GenerateResponse last = null;

        for (int attempt = 1; attempt <= maxRetries + 1; attempt++) {
            String raw = llm.chat(messages);
            var parsed = validator.extract(raw);

            if (!parsed.ambiguity().isEmpty()) {
                return GenerateResponse.builder()
                        .ok(false)
                        .intent(IntentType.AMBIGUOUS.name())
                        .ambiguityQuestion(parsed.ambiguity())
                        .attempts(attempt)
                        .warnings(List.of()).errors(List.of()).tablesUsed(List.of())
                        .build();
            }

            Set<String> known = new HashSet<>();
            loader.tables().keySet().forEach(k -> known.add(k.toUpperCase()));
            var check = validator.validate(parsed.sql(), known);

            List<String> warnings = new ArrayList<>();
            if (!parsed.warnings().isEmpty()) warnings.add(parsed.warnings());
            warnings.addAll(check.warnings());

            last = GenerateResponse.builder()
                    .ok(check.ok())
                    .intent(intent.name())
                    .sql(parsed.sql())
                    .explanation(parsed.explanation())
                    .warnings(warnings)
                    .errors(check.errors())
                    .tablesUsed(check.tables().stream().distinct().sorted().toList())
                    .attempts(attempt)
                    .build();

            if (check.ok()) {
                log.info("SQL gerado com sucesso (tentativa {}).", attempt);
                return last;
            }

            log.warn("Tentativa {} falhou: {}", attempt, check.errors());
            messages.add(Map.of("role", "assistant", "content", raw));
            messages.add(Map.of("role", "user", "content",
                    "A query anterior tem erros: " + check.errors() +
                    ". Corrige e devolve apenas o bloco ```sql``` + EXPLICAÇÃO + AVISOS. " +
                    "Dialeto Oracle, prefixo " + props.getSchemaPrefix() + "."));
        }
        return last;
    }
}