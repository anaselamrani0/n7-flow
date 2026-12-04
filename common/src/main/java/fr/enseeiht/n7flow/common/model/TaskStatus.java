package fr.enseeiht.n7flow.common;

public enum TaskStatus {
    PENDING, // En attente de ses dépendances
    READY, // Dépendances terminées, prête à être envoyée à un worker
    RUNNING, // En cours d'exécution sur un worker
    COMPLETED, // Terminé avec succes
    FAILED // Échec définitif

}
