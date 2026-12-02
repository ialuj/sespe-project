package mz.gov.sespe.agent.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExamplesFile {
    private List<ExampleDef> examples = new ArrayList<>();

	public ExamplesFile() {
		super();
		// TODO Auto-generated constructor stub
	}

	public List<ExampleDef> getExamples() {
		return examples;
	}

	public void setExamples(List<ExampleDef> examples) {
		this.examples = examples;
	}
}