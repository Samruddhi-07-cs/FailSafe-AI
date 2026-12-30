package com.failsafeai.engine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.failsafeai.dto.FailureChainResponse;
import com.failsafeai.entity.TaskDependencyEntity;
import com.failsafeai.entity.TaskEntity;
import com.failsafeai.entity.TaskStatus;

@Component
public class FailureChainAnalyzer {

    public FailureChainResponse analyze(List<TaskEntity> tasks, List<TaskDependencyEntity> dependencies) {
        Map<Long, List<Long>> downstream = new HashMap<>();
        Map<Long, String> titles = new HashMap<>();
        Map<Long, String> statuses = new HashMap<>();
        for (TaskEntity task : tasks) {
            titles.put(task.getId(), task.getTitle());
            statuses.put(task.getId(), task.getStatus().name());
            downstream.putIfAbsent(task.getId(), new ArrayList<>());
        }
        for (TaskDependencyEntity dependency : dependencies) {
            downstream.computeIfAbsent(dependency.getPrerequisiteTask().getId(), ignored -> new ArrayList<>())
                    .add(dependency.getDependentTask().getId());
        }

        List<FailureChainResponse.FailureChainNode> blocked = new ArrayList<>();
        for (TaskEntity task : tasks) {
            if (task.getStatus() == TaskStatus.BLOCKED || task.getStatus() == TaskStatus.PENDING) {
                blocked.add(new FailureChainResponse.FailureChainNode(task.getId(), task.getTitle(),
                        task.getStatus().name(), downstreamTasks(task.getId(), downstream)));
            }
        }

        List<Long> criticalIds = criticalPath(tasks, downstream);
        List<String> criticalTitles = criticalIds.stream().map(titles::get).toList();
        List<FailureChainResponse.FailureChainEdge> edges = dependencies.stream()
                .map(dependency -> new FailureChainResponse.FailureChainEdge(
                        dependency.getPrerequisiteTask().getId(), dependency.getDependentTask().getId()))
                .toList();
        return new FailureChainResponse(blocked.size(), blocked, edges, criticalIds, criticalTitles);
    }

    private List<Long> downstreamTasks(Long start, Map<Long, List<Long>> downstream) {
        List<Long> result = new ArrayList<>();
        Set<Long> visited = new HashSet<>();
        ArrayDeque<Long> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            Long current = queue.removeFirst();
            for (Long child : downstream.getOrDefault(current, List.of())) {
                if (visited.add(child)) {
                    result.add(child);
                    queue.add(child);
                }
            }
        }
        return result;
    }

    private List<Long> criticalPath(List<TaskEntity> tasks, Map<Long, List<Long>> downstream) {
        if (tasks.isEmpty()) {
            return List.of();
        }
        Set<Long> visited = new HashSet<>();
        List<Long> longest = List.of();
        for (TaskEntity task : tasks) {
            if (visited.add(task.getId())) {
                List<Long> path = longestPath(task.getId(), downstream, visited);
                if (path.size() > longest.size()) {
                    longest = path;
                }
            }
        }
        return longest;
    }

    private List<Long> longestPath(Long start, Map<Long, List<Long>> downstream, Set<Long> globalVisited) {
        List<Long> longest = List.of(start);
        for (Long child : downstream.getOrDefault(start, List.of())) {
            List<Long> candidate = new ArrayList<>();
            candidate.add(start);
            candidate.addAll(longestPath(child, downstream, globalVisited));
            if (candidate.size() > longest.size()) {
                longest = candidate;
            }
        }
        return longest;
    }
}
