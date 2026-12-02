package mz.gov.sespe.agent.service;

import mz.gov.sespe.agent.model.ExampleDef;
import mz.gov.sespe.agent.model.IntentType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class PromptBuilderService {

    private static final String SYSTEM_PROMPT_TEMPLATE = String.join("\n",
            "És um Engenheiro de Base de Dados Sénior, especialista em Oracle SQL.",
            "O teu trabalho é gerar scripts SQL válidos para a base de dados SESPE **sem os executar**.",
            "",
            "## DIRETRIZES OBRIGATÓRIAS",
            "1. Dialeto: **ORACLE SQL**.",
            "2. Usa APENAS tabelas e colunas do schema fornecido. Nunca inventes nomes.",
            "3. Prefixa tabelas com \"%1$s\". (ex.: SELECT * FROM \"%1$s\".\"PAYMENT\")",
            "4. Aplica as regras de negócio do contexto (ex.: LOOKUP filtra por CLASS_TYPE).",
            "5. Para limitar linhas em SELECT: usa FETCH FIRST 100 ROWS ONLY.",
            "6. Datas: SYSDATE para agora, TRUNC(SYSDATE) para hoje, SYSDATE - 30 para 'últimos 30 dias'.",
            "7. Para INSERT: usa bind variables (ex.: :created_by, SYSDATE) — não inventes auditoria.",
            "8. Para UPDATE/DELETE: exige WHERE. Se o pedido não a der, devolve AMBIGUIDADE:.",
            "9. Se o pedido for ambíguo, pergunta antes de assumir — devolve AMBIGUIDADE: com a pergunta.",
            "10. Antes do nome da tabela, view, sequência, etc acrescenta sempre o nome do esquema SESPEFRONT para que não haja erros.",
            "",
            "## FORMATO DE RESPOSTA OBRIGATÓRIO",
            "```sql",
            "-- (comentário curto com a lógica)",
            "<SQL>",
            "```",
            "EXPLICAÇÃO: <1-2 linhas em português>",
            "AVISOS: <opcional: riscos, pressupostos, performance>",
            "",
            "Se for ambíguo, NÃO devolvas SQL — apenas:",
            "AMBIGUIDADE: <pergunta ao utilizador>",
            "",
            "## CONTEXTO DO SCHEMA E REGRAS",
            "%2$s"
    );

    public List<Map<String, String>> buildMessages(
            String question,
            String context,
            IntentType intent,
            List<ExampleDef> examples,
            String schemaPrefix,
            int maxExamples) {

        List<Map<String, String>> messages = new ArrayList<>();

        String systemPrompt = SYSTEM_PROMPT_TEMPLATE.formatted(schemaPrefix, context);
        messages.add(Map.of("role", "system", "content", systemPrompt));

        int added = 0;
        if (examples != null) {
            for (ExampleDef ex : examples) {
                if (ex.getIntent() != null
                        && ex.getIntent().equalsIgnoreCase(intent.name())
                        && added < maxExamples) {
                    messages.add(Map.of("role", "user", "content", ex.getQuestion()));
                    messages.add(Map.of("role", "assistant", "content", ex.getAnswer()));
                    added++;
                }
            }
        }

        messages.add(Map.of("role", "user", "content", question));

        return messages;
    }

    public List<Map<String, String>> buildMessages(String question, String context, String schemaPrefix) {
        return buildMessages(question, context, IntentType.OTHER, List.of(), schemaPrefix, 0);
    }
}