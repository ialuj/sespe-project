package mz.gov.sespe.agent.dto;

import java.util.List;

public record GenerateResponse(
        boolean ok,
        String intent,
        String sql,
        String explanation,
        List<String> warnings,
        List<String> errors,
        List<String> tablesUsed,
        int attempts,
        String ambiguityQuestion
) {

    // ── Static factory methods (substituem o builder) ──────────

    public static GenerateResponse success(
            String intent, String sql, String explanation,
            List<String> warnings, List<String> tablesUsed, int attempts) {
        return new GenerateResponse(
                true, intent, sql, explanation,
                warnings != null ? warnings : List.of(),
                List.of(),
                tablesUsed != null ? tablesUsed : List.of(),
                attempts,
                null
        );
    }

    public static GenerateResponse failure(
            String intent, String sql, String explanation,
            List<String> warnings, List<String> errors,
            List<String> tablesUsed, int attempts) {
        return new GenerateResponse(
                false, intent, sql, explanation,
                warnings != null ? warnings : List.of(),
                errors != null ? errors : List.of(),
                tablesUsed != null ? tablesUsed : List.of(),
                attempts,
                null
        );
    }

    public static GenerateResponse ambiguous(String question, int attempts) {
        return new GenerateResponse(
                false, "AMBIGUOUS", "", "",
                List.of(), List.of(), List.of(),
                attempts, question
        );
    }

    // ── "Builder" manual (cadeia fluente) ──────────────────────

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private boolean ok;
        private String intent;
        private String sql = "";
        private String explanation = "";
        private List<String> warnings = List.of();
        private List<String> errors = List.of();
        private List<String> tablesUsed = List.of();
        private int attempts = 0;
        private String ambiguityQuestion;

        public Builder ok(boolean ok)                { this.ok = ok; return this; }
        public Builder intent(String intent)         { this.intent = intent; return this; }
        public Builder sql(String sql)               { this.sql = sql; return this; }
        public Builder explanation(String e)         { this.explanation = e; return this; }
        public Builder warnings(List<String> w)      { this.warnings = w != null ? w : List.of(); return this; }
        public Builder errors(List<String> e)        { this.errors = e != null ? e : List.of(); return this; }
        public Builder tablesUsed(List<String> t)    { this.tablesUsed = t != null ? t : List.of(); return this; }
        public Builder attempts(int a)               { this.attempts = a; return this; }
        public Builder ambiguityQuestion(String q)   { this.ambiguityQuestion = q; return this; }

        public GenerateResponse build() {
            return new GenerateResponse(ok, intent, sql, explanation,
                    warnings, errors, tablesUsed, attempts, ambiguityQuestion);
        }
    }
}