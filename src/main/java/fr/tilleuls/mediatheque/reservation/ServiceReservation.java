package fr.tilleuls.mediatheque.reservation;

import fr.tilleuls.mediatheque.emprunt.EmpruntRepository;
import fr.tilleuls.mediatheque.model.Adherent;
import fr.tilleuls.mediatheque.model.Document;
import fr.tilleuls.mediatheque.model.Categorie;
import fr.tilleuls.mediatheque.model.Reservation;
import fr.tilleuls.mediatheque.model.StatutReservation;

import java.time.Clock;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.time.LocalDate;

/**
 * Réservations de documents. Règles métier : docs/SPEC_RESERVATION.md
 */
public class ServiceReservation {

    private final ReservationRepository reservations;
    private final EmpruntRepository emprunts;
    private final Clock horloge;

    public ServiceReservation(ReservationRepository reservations, EmpruntRepository emprunts, Clock horloge) {
        this.reservations = reservations;
        this.emprunts = emprunts;
        this.horloge = horloge;
    }

    /**
     * US 1 : un adhérent réserve un document.
     *
     * @throws ReservationRefuseeException si la réservation n'est pas possible
     */
    public Reservation reserver(Adherent adherent, Document document) {
        if(!emprunts.estEmprunte(document.code())) {
            throw new ReservationRefuseeException("Le document est disponible en rayon");
        }
        
        boolean dejaReserve = reservations.duDocument(document.code()).stream()
                .filter(this::estEnCours)
                .anyMatch(r -> r.adherent().numero().equals(adherent.numero()));
        if (dejaReserve) {
            throw new ReservationRefuseeException(
                    "Vous avez déjà une réservation pour ce document.");
        }

        int quotaMax = adherent.categorie() == Categorie.ENFANT ? 1 : 3;
        long enCours = reservations.deLAdherent(adherent.numero()).stream()
                .filter(this::estEnCours)
                .count();
        if (enCours >= quotaMax) {
            throw new ReservationRefuseeException(
                    "Nombre maximum de réservations en cours atteint");
        }

        Reservation reservation = new Reservation(adherent, document, LocalDate.now(horloge));
        reservations.enregistrer(reservation);
        return reservation;
    }

    /**
     * US 2 : le document vient d'être rendu à l'accueil.
     *
     * @return la réservation mise à disposition, ou vide si personne n'attendait ce document
     */
    public Optional<Reservation> documentRendu(Document document) {
        // TODO US 2
        throw new UnsupportedOperationException("Pas encore implémenté");
    }

    /**
     * US 3 : traitement lancé chaque matin par l'accueil.
     *
     * @return les réservations qui viennent d'expirer
     */
    public List<Reservation> expirerReservations() {
        LocalDate aujourdhui = LocalDate.now(horloge);
        List<Reservation> expirees = new ArrayList<>();

        return expirees;
    }

    private boolean estEnCours(Reservation reservation) {
        return reservation.statut() == StatutReservation.EN_ATTENTE
                || reservation.statut() == StatutReservation.DISPONIBLE;
    }
}
