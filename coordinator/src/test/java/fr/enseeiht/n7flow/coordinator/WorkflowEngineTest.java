package fr.enseeiht.n7flow.coordinator;

import org.junit.jupiter.api.Test;

import fr.enseeiht.n7flow.common.model.TaskDefinition;
import fr.enseeiht.n7flow.common.model.WorkflowDag;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class WorkflowEngineTest {

    @Test
    void shouldBuildDiamondDag() {
        TaskDefinition taskA = new TaskDefinition("A", "echo A", List.of());
        TaskDefinition taskB = new TaskDefinition("B", "echo B", List.of("A"));
        TaskDefinition taskC = new TaskDefinition("C", "echo C", List.of("A"));
        TaskDefinition taskD = new TaskDefinition("D", "echo D", List.of("B", "C"));

        WorkflowDag dag = new WorkflowDag("wf-diamond", List.of(taskA, taskB, taskC, taskD));

        WorkflowEngine engine = new WorkflowEngine(dag);

        // At running state
        assertEquals(List.of(taskA), engine.getReadyTasks());
        assertEquals(false, engine.isWorkflowCompleted());

        // Task A ends
        engine.markTaskCompleted("A");
        List<TaskDefinition> afterA = engine.getReadyTasks();
        assertEquals(2, afterA.size());
        assertTrue(afterA.containsAll(List.of(taskB, taskC)));

        // Only task B ends
        engine.markTaskCompleted("B");
        assertEquals(List.of(taskC), engine.getReadyTasks());

        // Task C ends
        engine.markTaskCompleted("C");
        assertEquals(List.of(taskD), engine.getReadyTasks());

        // Task D ends
        engine.markTaskCompleted("D");
        assertEquals(List.of(), engine.getReadyTasks());
        assertEquals(true, engine.isWorkflowCompleted());

    }

}
