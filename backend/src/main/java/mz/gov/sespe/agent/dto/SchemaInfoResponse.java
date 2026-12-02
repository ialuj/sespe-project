package mz.gov.sespe.agent.dto;

import java.util.List;

public record SchemaInfoResponse(
        String dialect,
        String schemaPrefix,
        int totalTables,
        List<TableInfo> tables
) {
    public record TableInfo(String name, String description, int columns) {}
}