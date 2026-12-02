package mz.gov.sespe.agent.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateRequest(
        @NotBlank @Size(min = 3, max = 2000) String question,
        @Min(1) @Max(5) Integer maxAttempts
) {
    public int maxAttemptsOrDefault() {
        return maxAttempts == null ? 2 : maxAttempts;
    }
}