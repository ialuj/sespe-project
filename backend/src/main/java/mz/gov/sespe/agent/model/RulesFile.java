package mz.gov.sespe.agent.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RulesFile {
    private List<String> rules = new ArrayList<>();

	public RulesFile() {
		super();
		// TODO Auto-generated constructor stub
	}

	public List<String> getRules() {
		return rules;
	}

	public void setRules(List<String> rules) {
		this.rules = rules;
	}
}