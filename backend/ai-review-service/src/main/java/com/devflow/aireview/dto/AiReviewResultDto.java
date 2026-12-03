package com.devflow.aireview.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AiReviewResultDto {

    @NotBlank
    private String summary;

    @NotNull
    @Valid
    private List<ReviewFindingDto> findings;

    public AiReviewResultDto() {
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<ReviewFindingDto> getFindings() {
        return findings;
    }

    public void setFindings(List<ReviewFindingDto> findings) {
        this.findings = findings;
    }
}