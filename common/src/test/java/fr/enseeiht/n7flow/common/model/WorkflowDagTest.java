package fr.enseeiht.n7flow.common.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class WorkflowDagTest {

    @Test
    void shouldBuildValidDagSuccessfully() {
        // Scénario : A -> B et A -> C (un diamant ou arbre simple)
        TaskDefinition taskA = new TaskDefinition("A", "echo A", List.of());
        TaskDefinition taskB = new TaskDefinition("B", "echo B", List.of("A"));
        TaskDefinition taskC = new TaskDefinition("C", "echo C", List.of("A"));

        WorkflowDag dag = new WorkflowDag("wf-valid", List.of(taskA, taskB, taskC));

        assertEquals(3, dag.getTasks().size());
        assertEquals(List.of("B", "C"), dag.getDependents("A"));
    }

    @Test
    void shouldThrowExceptionWhenCycleDetected() {
        // Scénario : A dépend de B, et B dépend de A
        TaskDefinition taskA = new TaskDefinition("A", "echo A", List.of("B"));
        TaskDefinition taskB = new TaskDefinition("B", "echo B", List.of("A"));

        assertThrows(IllegalStateException.class, () -> {
            new WorkflowDag("wf-cycle", List.of(taskA, taskB));
        });
    }

    @Test
    void shouldThrowExceptionWhenDependencyDoesNotExist() {
        // TODO 1 : Crée une tâche "A" qui dépend d'une tâche "Z" qui n'est pas dans la
        // liste.
        TaskDefinition taskZ = new TaskDefinition("Z", "echo Z", List.of());
        TaskDefinition taskA = new TaskDefinition("A", "echo A", List.of("Z"));
        // Vérifie avec assertThrows que cela lève une IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> {
            new WorkflowDag("wf-nondep", List.of(taskA));
        });
    }

    @Test
    void shouldThrowExceptionWhenDuplicateTaskId() {
        // TODO 2 : Crée deux tâches ayant le même identifiant "A".
        TaskDefinition taskA1 = new TaskDefinition("A", "echo A1", List.of());
        TaskDefinition taskA2 = new TaskDefinition("A", "echo A2", List.of());
        // Vérifie avec assertThrows que cela lève une IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> {
            new WorkflowDag("wf-dupId", List.of(taskA1, taskA2));
        });
    }
}