package mz.gov.sespe.agent.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import mz.gov.sespe.agent.dto.GenerateRequest;
import mz.gov.sespe.agent.dto.GenerateResponse;
import mz.gov.sespe.agent.dto.SchemaInfoResponse;
import mz.gov.sespe.agent.service.SchemaLoaderService;
import mz.gov.sespe.agent.service.SespeAgentService;

@RestController
@RequestMapping("/api")
public class GenerateController {

    private final SespeAgentService agent;
    private final SchemaLoaderService loader;
    
    public GenerateController(SespeAgentService agent, SchemaLoaderService loader) {
    	this.agent = agent;
    	this.loader = loader;
    }

    @PostMapping("/generate")
    public ResponseEntity<GenerateResponse> generate(@Valid @RequestBody GenerateRequest req) {
        return ResponseEntity.ok(agent.generate(req.question(), req.maxAttemptsOrDefault()));
    }

    @GetMapping("/schema")
    public ResponseEntity<SchemaInfoResponse> schema() {
        var tables = loader.tables().values().stream()
                .map(t -> new SchemaInfoResponse.TableInfo(
                        t.getName(), t.getDescription(), t.getColumns().size()))
                .toList();
        return ResponseEntity.ok(new SchemaInfoResponse(
                loader.dialect(), loader.schemaPrefix(), tables.size(), tables));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}