package com.failsafeai.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.failsafeai.dto.FailureChainResponse;
import com.failsafeai.dto.RecommendationResponse;
import com.failsafeai.dto.RiskAssessmentResponse;
import com.failsafeai.dto.SimulationRequest;
import com.failsafeai.dto.SimulationResponse;
import com.failsafeai.service.RiskAnalysisService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/applications/{applicationId}")
public class RiskAnalysisController {

    private final RiskAnalysisService analysis;

    public RiskAnalysisController(RiskAnalysisService analysis) {
        this.analysis = analysis;
    }

    @GetMapping("/risk")
    public RiskAssessmentResponse risk(Authentication authentication, @PathVariable Long applicationId) {
        return analysis.calculateRisk(authentication.getName(), applicationId);
    }

    @GetMapping("/failure-chain")
    public FailureChainResponse failureChain(Authentication authentication, @PathVariable Long applicationId) {
        return analysis.failureChain(authentication.getName(), applicationId);
    }

    @GetMapping("/recommendations")
    public List<RecommendationResponse> recommendations(Authentication authentication,
            @PathVariable Long applicationId) {
        return analysis.recommendations(authentication.getName(), applicationId);
    }

    @PostMapping("/simulate")
    public SimulationResponse simulate(Authentication authentication, @PathVariable Long applicationId,
            @Valid @RequestBody SimulationRequest request) {
        return analysis.simulate(authentication.getName(), applicationId, request);
    }
}
