package mz.gov.sespe.agent.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.HashMap;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SemanticFile {
    private Map<String, String> synonyms = new HashMap<>();

	public SemanticFile() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Map<String, String> getSynonyms() {
		return synonyms;
	}

	public void setSynonyms(Map<String, String> synonyms) {
		this.synonyms = synonyms;
	}
}