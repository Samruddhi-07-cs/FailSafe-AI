package com.failsafeai.dto;

import java.util.List;

public record FailureChainResponse(
        int blockedTaskCount,
        List<FailureChainNode> blockedTasks,
        List<FailureChainEdge> edges,
        List<Long> criticalPathTaskIds,
        List<String> criticalPathTitles) {

    public record FailureChainNode(Long id, String title, String status, List<Long> downstreamTaskIds) {

    }

    public record FailureChainEdge(Long prerequisiteTaskId, Long dependentTaskId) {

    }
}
