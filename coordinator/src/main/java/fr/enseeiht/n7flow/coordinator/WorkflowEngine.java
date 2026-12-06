package fr.enseeiht.n7flow.coordinator;

import fr.enseeiht.n7flow.common.model.TaskDefinition;
import fr.enseeiht.n7flow.common.model.TaskStatus;
import fr.enseeiht.n7flow.common.model.WorkflowDag;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class WorkflowEngine {

    private final WorkflowDag dag;
    private final Map<String, TaskStatus> taskStatuses;

    public WorkflowEngine(WorkflowDag dag) {
        this.dag = Objects.requireNonNull(dag, "Le DAG ne peut pas être null");
        this.taskStatuses = new HashMap<>();
        // Initialisation des statuts :
        // On parcourt toutes les tâches du DAG via dag.getTasks().values()
        for (TaskDefinition task : dag.getTasks().values()) {
            if (task.dependencies().isEmpty()) {
                taskStatuses.put(task.id(), TaskStatus.READY);
            } else {
                taskStatuses.put(task.id(), TaskStatus.PENDING);
            }
        }
    }

    public List<TaskDefinition> getReadyTasks() {
        // On parcours taskStatuses (ou dag.getTasks().values()).
        // Ajoute dans une liste les TaskDefinition dont le statut vaut
        // TaskStatus.READY.
        List<TaskDefinition> readyList = new ArrayList<>();
        for (TaskDefinition task : dag.getTasks().values()) {
            if (taskStatuses.get(task.id()) == TaskStatus.READY) {
                readyList.add(task);
            }
        }
        return readyList;
    }

    public void markTaskCompleted(String taskId) {
        // 1. Vérifie que taskId existe dans taskStatuses (sinon lève
        // IllegalArgumentException).
        // 2. Mets son statut à TaskStatus.COMPLETED.
        // 3. Parcours ses enfants directs avec dag.getDependents(taskId).
        // 4. Pour chaque enfant, récupère sa TaskDefinition avec
        // dag.getTasks().get(childId),
        // et vérifie si TOUTES ses dépendances sont au statut COMPLETED.
        // Si oui, passe le statut de cet enfant à TaskStatus.READY.
        if (taskStatuses.containsKey(taskId)) {
            taskStatuses.put(taskId, TaskStatus.COMPLETED);
            for (String childId : dag.getDependents(taskId)) {
                TaskDefinition childTask = dag.getTasks().get(childId);
                if (childTask.dependencies().stream()
                        .allMatch(depId -> taskStatuses.get(depId) == TaskStatus.COMPLETED)) {
                    taskStatuses.put(childId, TaskStatus.READY);
                }
            }
        } else {
            throw new IllegalArgumentException("Tâche inconnue : " + taskId);
        }
    }

    public boolean isWorkflowCompleted() {
        // On vérifie que tous les statuts dans taskStatuses.values() sont
        // TaskStatus.COMPLETED.
        return taskStatuses.values().stream().allMatch(status -> status == TaskStatus.COMPLETED);
    }
}