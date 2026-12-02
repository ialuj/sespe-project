package mz.gov.sespe.agent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "sespe.agent")
public class AppProperties {
    private String dialect = "oracle";
    private String schemaPrefix = "SESPEFRONT";
    private int maxRetries = 2;
    private String examplesPath = "classpath:examples.yaml";
    private String schemaPath = "classpath:schema.yaml";
    private String semanticPath = "classpath:semantic_layer.yaml";
    private String rulesPath = "classpath:business_rules.yaml";
	public AppProperties() {
		super();
		// TODO Auto-generated constructor stub
	}
	public String getDialect() {
		return dialect;
	}
	public void setDialect(String dialect) {
		this.dialect = dialect;
	}
	public String getSchemaPrefix() {
		return schemaPrefix;
	}
	public void setSchemaPrefix(String schemaPrefix) {
		this.schemaPrefix = schemaPrefix;
	}
	public int getMaxRetries() {
		return maxRetries;
	}
	public void setMaxRetries(int maxRetries) {
		this.maxRetries = maxRetries;
	}
	public String getExamplesPath() {
		return examplesPath;
	}
	public void setExamplesPath(String examplesPath) {
		this.examplesPath = examplesPath;
	}
	public String getSchemaPath() {
		return schemaPath;
	}
	public void setSchemaPath(String schemaPath) {
		this.schemaPath = schemaPath;
	}
	public String getSemanticPath() {
		return semanticPath;
	}
	public void setSemanticPath(String semanticPath) {
		this.semanticPath = semanticPath;
	}
	public String getRulesPath() {
		return rulesPath;
	}
	public void setRulesPath(String rulesPath) {
		this.rulesPath = rulesPath;
	}
}