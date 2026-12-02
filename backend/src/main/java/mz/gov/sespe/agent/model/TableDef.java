package mz.gov.sespe.agent.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TableDef {
    private String name;
    private String description = "";
    private List<ColumnDef> columns = new ArrayList<>();
    private List<String> relationships = new ArrayList<>();
    private List<String> synonyms = new ArrayList<>();
    private List<String> commonFilters = new ArrayList<>();

    public TableDef() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<ColumnDef> getColumns() {
		return columns;
	}

	public void setColumns(List<ColumnDef> columns) {
		this.columns = columns;
	}

	public List<String> getRelationships() {
		return relationships;
	}

	public void setRelationships(List<String> relationships) {
		this.relationships = relationships;
	}

	public List<String> getSynonyms() {
		return synonyms;
	}

	public void setSynonyms(List<String> synonyms) {
		this.synonyms = synonyms;
	}

	public List<String> getCommonFilters() {
		return commonFilters;
	}

	public void setCommonFilters(List<String> commonFilters) {
		this.commonFilters = commonFilters;
	}

	public String toDdlCompact() {
        StringBuilder sb = new StringBuilder();
        sb.append("TABLE ").append(name).append("  -- ").append(description).append("\n");
        for (ColumnDef c : columns) {
            sb.append("  ").append(c.getName()).append(" ").append(c.getType());
            List<String> tags = new ArrayList<>();
            if (c.isPk()) tags.add("PK");
            if (c.isUq()) tags.add("UQ");
            if (c.getFk() != null && !c.getFk().isEmpty()) tags.add("FK→" + c.getFk());
            if (!tags.isEmpty()) sb.append(" [").append(String.join(",", tags)).append("]");
            if (c.getDescription() != null && !c.getDescription().isEmpty())
                sb.append("  -- ").append(c.getDescription());
            sb.append("\n");
        }
        if (!relationships.isEmpty())
            sb.append("  RELATIONS: ").append(String.join(" | ", relationships)).append("\n");
        if (!commonFilters.isEmpty())
            sb.append("  COMMON FILTERS: ").append(String.join(", ", commonFilters)).append("\n");
        return sb.toString();
    }
}