package mz.gov.sespe.agent.service;

import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.delete.Delete;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.update.Update;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SqlValidatorService {

    public record ParseResult(String sql, String explanation, String warnings, String ambiguity) {}
    public record ValidationResult(boolean ok, List<String> errors, List<String> warnings, List<String> tables) {}

    public ParseResult extract(String raw) {
        Matcher amb = Pattern
                .compile("AMBIGUIDADE:\\s*(.+)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL)
                .matcher(raw);
        if (amb.find()) return new ParseResult("", "", "", amb.group(1).trim());

        Matcher m = Pattern.compile("```sql\\s*(.*?)```", Pattern.DOTALL | Pattern.CASE_INSENSITIVE).matcher(raw);
        String sql = m.find() ? m.group(1).trim() : raw.trim();

        return new ParseResult(
                sql,
                extractBetween(raw, "EXPLICA[ÇC][ÃA]O:", "AVISOS?:"),
                extractBetween(raw, "AVISOS?:", null),
                ""
        );
    }

    private String extractBetween(String text, String startRegex, String endRegex) {
        try {
            Pattern p = Pattern.compile(startRegex + "\\s*(.+?)" +
                    (endRegex == null ? "$" : "(?=" + endRegex + ")"),
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
            Matcher m = p.matcher(text);
            return m.find() ? m.group(1).trim() : "";
        } catch (Exception e) { return ""; }
    }

    public ValidationResult validate(String sql, Set<String> knownTables) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        List<String> usedTables = new ArrayList<>();

        if (sql == null || sql.isBlank()) {
            errors.add("SQL vazio.");
            return new ValidationResult(false, errors, warnings, usedTables);
        }

        try {
            List<Statement> statements = CCJSqlParserUtil.parseStatements(sql).getStatements();
            TablesNamesFinder finder = new TablesNamesFinder();

            for (Statement stmt : statements) {
                // Força o tipo genérico para evitar "element type Object"
                List<String> tableList = new ArrayList<>(finder.getTableList(stmt));

                for (String t : tableList) {
                    String clean = t.contains(".") ? t.substring(t.lastIndexOf('.') + 1) : t;
                    clean = clean.replace("\"", "").toUpperCase();
                    usedTables.add(clean.toLowerCase());
                    if (!knownTables.contains(clean)) {
                        warnings.add("Tabela '" + t + "' não consta no schema oficial.");
                    }
                }

                if (stmt instanceof Update u && u.getWhere() == null) {
                    warnings.add("⚠️ UPDATE sem WHERE — afeta a tabela inteira.");
                }
                if (stmt instanceof Delete d && d.getWhere() == null) {
                    warnings.add("⚠️ DELETE sem WHERE — afeta a tabela inteira.");
                }
                if (stmt instanceof Select s
                        && s.getSelectBody() instanceof PlainSelect ps
                        && ps.getLimit() == null
                        && ps.getFetch() == null) {
                    warnings.add("SELECT sem limite de linhas — adiciona FETCH FIRST n ROWS ONLY.");
                }
            }
        } catch (Exception e) {
            errors.add("Erro de sintaxe SQL: " + e.getMessage());
            return new ValidationResult(false, errors, warnings, usedTables);
        }

        return new ValidationResult(errors.isEmpty(), errors, warnings, usedTables);
    }
}