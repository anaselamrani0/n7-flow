package fr.enseeiht.n7flow.common.model;

import java.util.List;
import java.util.Objects;

public record TaskDefinition(
        String id,
        String command,
        List<String> dependencies) {
    public TaskDefinition {
        Objects.requireNonNull(id, "L'identifiant de la tâche ne peut pas être null");
        Objects.requireNonNull(command, "La commande ne peut pas être null");
        // Copie défensive pour garantir l'immuabilité
        dependencies = (dependencies == null) ? List.of() : List.copyOf(dependencies);
    }
}
