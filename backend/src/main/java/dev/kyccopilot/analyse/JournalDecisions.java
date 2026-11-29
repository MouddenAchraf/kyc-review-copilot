package dev.kyccopilot.analyse;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;

/**
 * Journal des décisions, en mémoire pour l'instant (PostgreSQL viendra avec Docker).
 * On n'écrase jamais une décision : on ajoute une ligne. C'est le principe d'une piste d'audit.
 */
@Component
public class JournalDecisions {

    private final List<Decision> journal = new CopyOnWriteArrayList<>();

    public Decision enregistrer(Decision decision) {
        journal.add(decision);
        return decision;
    }

    public Optional<Decision> derniere(String dossierId) {
        List<Decision> copie = new ArrayList<>(journal);
        for (int i = copie.size() - 1; i >= 0; i--) {
            if (copie.get(i).dossierId().equals(dossierId)) {
                return Optional.of(copie.get(i));
            }
        }
        return Optional.empty();
    }

    public List<Decision> historique(String dossierId) {
        return journal.stream().filter(d -> d.dossierId().equals(dossierId)).toList();
    }
}
