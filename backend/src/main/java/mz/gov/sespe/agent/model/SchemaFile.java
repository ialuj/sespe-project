package mz.gov.sespe.agent.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SchemaFile {
    private String dialect = "oracle";
    private String schema = "";
    private List<TableDef> tables = new ArrayList<>();
	public SchemaFile() {
		super();
		// TODO Auto-generated constructor stub
	}
	public String getDialect() {
		return dialect;
	}
	public void setDialect(String dialect) {
		this.dialect = dialect;
	}
	public String getSchema() {
		return schema;
	}
	public void setSchema(String schema) {
		this.schema = schema;
	}
	public List<TableDef> getTables() {
		return tables;
	}
	public void setTables(List<TableDef> tables) {
		this.tables = tables;
	}
}