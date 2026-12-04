package fr.enseeiht.n7flow.common.model;

import java.util.*;

public class WorkflowDag {
    private final String workflowId;
    private final Map<String, TaskDefinition> tasks;
    private final Map<String, List<String>> adjacencyList; // Parent -> Enfants qui en dépendent

    public WorkflowDag(String workflowId, List<TaskDefinition> taskList) {
        this.workflowId = Objects.requireNonNull(workflowId);
        this.tasks = new LinkedHashMap<>();
        this.adjacencyList = new HashMap<>();

        for (TaskDefinition task : taskList) {
            if (tasks.putIfAbsent(task.id(), task) != null) {
                throw new IllegalArgumentException("Tâche en double détectée : " + task.id());
            }
            adjacencyList.put(task.id(), new ArrayList<>());
        }

        buildAndValidateGraph();
    }

    private void buildAndValidateGraph() {
        Map<String, Integer> inDegree = new HashMap<>();
        for (String taskId : tasks.keySet()) {
            inDegree.put(taskId, 0);
        }

        // 1. Construction des arêtes et calcul des degrés entrants
        for (TaskDefinition task : tasks.values()) {
            for (String depId : task.dependencies()) {
                if (!tasks.containsKey(depId)) {
                    throw new IllegalArgumentException(
                            "La tâche '" + task.id() + "' dépend d'une tâche inexistante : '" + depId + "'");
                }
                adjacencyList.get(depId).add(task.id());
                inDegree.merge(task.id(), 1, Integer::sum);
            }
        }

        // 2. Algorithme de Kahn pour vérifier l'absence de cycles
        Queue<String> queue = new ArrayDeque<>();
        for (var entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        int visitedCount = 0;
        while (!queue.isEmpty()) {
            String current = queue.poll();
            visitedCount++;

            for (String dependent : adjacencyList.get(current)) {
                int newDegree = inDegree.get(dependent) - 1;
                inDegree.put(dependent, newDegree);
                if (newDegree == 0) {
                    queue.add(dependent);
                }
            }
        }

        if (visitedCount != tasks.size()) {
            throw new IllegalStateException(
                    "Cycle détecté dans le workflow '" + workflowId + "' : exécution impossible.");
        }
    }

    public String getWorkflowId() {
        return workflowId;
    }

    public Map<String, TaskDefinition> getTasks() {
        return Collections.unmodifiableMap(tasks);
    }

    public List<String> getDependents(String taskId) {
        return Collections.unmodifiableList(adjacencyList.getOrDefault(taskId, List.of()));
    }
}