package fr.tilleuls.mediatheque.reservation;

import fr.tilleuls.mediatheque.emprunt.EmpruntRepository;
import fr.tilleuls.mediatheque.emprunt.EmpruntRepositoryEnMemoire;
import fr.tilleuls.mediatheque.model.Adherent;
import fr.tilleuls.mediatheque.model.Categorie;
import fr.tilleuls.mediatheque.model.Document;
import fr.tilleuls.mediatheque.model.Emprunt;
import fr.tilleuls.mediatheque.model.Reservation;
import fr.tilleuls.mediatheque.model.StatutReservation;
import fr.tilleuls.mediatheque.model.TypeDocument;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ServiceReservationTest {

    private final ReservationRepository reservations = new ReservationRepositoryEnMemoire();
    private final EmpruntRepository emprunts = new EmpruntRepositoryEnMemoire();
    private final HorlogeFixable horloge = new HorlogeFixable(LocalDate.of(2026, 11, 10));
    private final ServiceReservation service = new ServiceReservation(reservations, emprunts, horloge);

    private final Adherent adulte = new Adherent("A-0001", "M. Petit", Categorie.ADULTE);
    private final Adherent autreAdulte = new Adherent("A-0002", "Mme Leroy", Categorie.ADULTE);
    private final Adherent enfant = new Adherent("E-0001", "Léo Martin", Categorie.ENFANT);

    private Document documentEmprunte(String code) {
        Document doc = new Document(code, "Document " + code, TypeDocument.LIVRE);
        Adherent emprunteur = new Adherent("A-9999", "Mme Dupont", Categorie.ADULTE);
        emprunts.enregistrer(new Emprunt(emprunteur, doc, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 22)));
        return doc;
    }

    // --- US 1 : Réserver un document (R1 à R4) ---

    @Test
    void r1_r4_reserver_un_document_emprunte_cree_une_reservation_en_attente() {
        Document doc = documentEmprunte("L-0001");

        Reservation res = service.reserver(adulte, doc);

        assertEquals(adulte, res.adherent());
        assertEquals(doc, res.document());
        assertEquals(LocalDate.of(2026, 11, 10), res.dateReservation());
        assertEquals(StatutReservation.EN_ATTENTE, res.statut());
        assertNull(res.dateLimiteRetrait());
    }

    @Test
    void r1_reserver_un_document_disponible_en_rayon_est_refuse() {
        Document docDisponible = new Document("L-0002", "Disponible", TypeDocument.LIVRE);

        ReservationRefuseeException ex = assertThrows(
                ReservationRefuseeException.class,
                () -> service.reserver(adulte, docDisponible)
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    void r2_un_adherent_ne_peut_pas_reserver_deux_fois_le_meme_document_en_attente() {
        Document doc = documentEmprunte("L-0001");
        service.reserver(adulte, doc);

        ReservationRefuseeException ex = assertThrows(
                ReservationRefuseeException.class,
                () -> service.reserver(adulte, doc)
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    void r2_un_adherent_ne_peut_pas_reserver_un_document_deja_disponible_pour_lui() {
        Document doc = documentEmprunte("L-0001");
        service.reserver(adulte, doc);
        service.documentRendu(doc);

        assertThrows(ReservationRefuseeException.class, () -> service.reserver(adulte, doc));
    }

    @Test
    void r2_un_adherent_peut_reserver_a_nouveau_apres_expiration_de_sa_reservation() {
        Document doc = documentEmprunte("L-0001");
        service.reserver(adulte, doc);
        horloge.fixerDate(LocalDate.of(2026, 11, 18));
        service.documentRendu(doc); // limite samedi 21/11
        horloge.fixerDate(LocalDate.of(2026, 11, 22));
        service.expirerReservations();

        Reservation nouvelle = service.reserver(adulte, doc);

        assertEquals(StatutReservation.EN_ATTENTE, nouvelle.statut());
    }

    @Test
    void r3_un_adulte_peut_avoir_3_reservations_en_cours_mais_pas_4() {
        service.reserver(adulte, documentEmprunte("L-0001"));
        service.reserver(adulte, documentEmprunte("L-0002"));
        service.reserver(adulte, documentEmprunte("L-0003"));

        ReservationRefuseeException ex = assertThrows(
                ReservationRefuseeException.class,
                () -> service.reserver(adulte, documentEmprunte("L-0004"))
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    void r3_un_enfant_peut_avoir_1_reservation_en_cours_mais_pas_2() {
        service.reserver(enfant, documentEmprunte("L-0001"));

        ReservationRefuseeException ex = assertThrows(
                ReservationRefuseeException.class,
                () -> service.reserver(enfant, documentEmprunte("L-0002"))
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    void r3_une_reservation_expiree_libere_le_quota_de_l_adherent() {
        Document doc1 = documentEmprunte("L-0001");
        service.reserver(enfant, doc1);
        horloge.fixerDate(LocalDate.of(2026, 11, 18));
        service.documentRendu(doc1); // limite samedi 21/11
        horloge.fixerDate(LocalDate.of(2026, 11, 22));
        service.expirerReservations();

        Reservation res2 = service.reserver(enfant, documentEmprunte("L-0002"));

        assertEquals(StatutReservation.EN_ATTENTE, res2.statut());
    }

    // --- US 2 : Mettre le document de côté quand il est rendu (R4 à R7) ---

    @Test
    void r4_r5_r6_document_rendu_active_la_plus_ancienne_reservation_avec_date_limite_ouvrable() {
        Document doc = documentEmprunte("L-0001");
        Reservation premiere = service.reserver(adulte, doc);
        horloge.fixerDate(LocalDate.of(2026, 11, 12));
        Reservation deuxieme = service.reserver(autreAdulte, doc);

        // Retour mercredi 18/11 -> +3 jours = samedi 21/11 (jour ouvrable)
        horloge.fixerDate(LocalDate.of(2026, 11, 18));
        Optional<Reservation> miseADispo = service.documentRendu(doc);

        assertTrue(miseADispo.isPresent());
        assertEquals(premiere, miseADispo.get());
        assertEquals(StatutReservation.DISPONIBLE, premiere.statut());
        assertEquals(LocalDate.of(2026, 11, 21), premiere.dateLimiteRetrait());
        assertEquals(StatutReservation.EN_ATTENTE, deuxieme.statut());
    }

    @Test
    void r6_date_limite_tombant_un_dimanche_est_reportee_au_mardi() {
        Document doc = documentEmprunte("L-0001");
        service.reserver(adulte, doc);

        // Jeudi 19/11 + 3 jours = dimanche 22/11 -> reporté au mardi 24/11
        horloge.fixerDate(LocalDate.of(2026, 11, 19));
        Reservation res = service.documentRendu(doc).orElseThrow();

        assertEquals(LocalDate.of(2026, 11, 24), res.dateLimiteRetrait());
    }

    @Test
    void r6_date_limite_tombant_un_lundi_est_reportee_au_mardi() {
        Document doc = documentEmprunte("L-0001");
        service.reserver(adulte, doc);

        // Vendredi 20/11 + 3 jours = lundi 23/11 -> reporté au mardi 24/11
        horloge.fixerDate(LocalDate.of(2026, 11, 20));
        Reservation res = service.documentRendu(doc).orElseThrow();

        assertEquals(LocalDate.of(2026, 11, 24), res.dateLimiteRetrait());
    }

    @Test
    void r7_document_rendu_sans_reservation_en_attente_retourne_vide() {
        Document doc = documentEmprunte("L-0001");

        Optional<Reservation> resultat = service.documentRendu(doc);

        assertTrue(resultat.isEmpty());
    }

    // --- US 3 : Expirer les réservations non retirées (R8 et R9) ---

    @Test
    void r8_reservation_disponible_reste_valable_le_jour_de_sa_date_limite_incluse() {
        Document doc = documentEmprunte("L-0001");
        service.reserver(adulte, doc);
        horloge.fixerDate(LocalDate.of(2026, 11, 19));
        Reservation res = service.documentRendu(doc).orElseThrow(); // limite mardi 24/11

        horloge.fixerDate(LocalDate.of(2026, 11, 24));
        List<Reservation> expirees = service.expirerReservations();

        assertTrue(expirees.isEmpty());
        assertEquals(StatutReservation.DISPONIBLE, res.statut());
    }

    @Test
    void r8_r9_scenario_complet_expiration_le_lendemain_et_passage_au_suivant() {
        Document lesMiserables = documentEmprunte("L-0001");

        // 10/11 : M. Petit réserve, 12/11 : Mme Leroy réserve
        Reservation resPetit = service.reserver(adulte, lesMiserables);
        horloge.fixerDate(LocalDate.of(2026, 11, 12));
        Reservation resLeroy = service.reserver(autreAdulte, lesMiserables);

        // Jeudi 19/11 : retour -> M. Petit disponible jusqu'au mardi 24/11
        horloge.fixerDate(LocalDate.of(2026, 11, 19));
        service.documentRendu(lesMiserables);

        // Mercredi 25/11 : M. Petit expire, Mme Leroy devient disponible jusqu'au samedi 28/11
        horloge.fixerDate(LocalDate.of(2026, 11, 25));
        List<Reservation> expirees = service.expirerReservations();

        assertEquals(List.of(resPetit), expirees);
        assertEquals(StatutReservation.EXPIREE, resPetit.statut());
        assertEquals(StatutReservation.DISPONIBLE, resLeroy.statut());
        assertEquals(LocalDate.of(2026, 11, 28), resLeroy.dateLimiteRetrait());
    }

    @Test
    void r9_date_limite_du_suivant_apres_expiration_est_aussi_reportee_si_dimanche_ou_lundi() {
        Document doc = documentEmprunte("L-0001");
        service.reserver(adulte, doc);
        service.reserver(autreAdulte, doc);

        // Retour vendredi 20/11 -> limite mardi 24/11
        horloge.fixerDate(LocalDate.of(2026, 11, 20));
        service.documentRendu(doc);

        // Expiration jeudi 26/11 -> +3 jours = dimanche 29/11 -> reporté au mardi 01/12
        horloge.fixerDate(LocalDate.of(2026, 11, 26));
        service.expirerReservations();

        Reservation resSuivante = reservations.duDocument("L-0001").get(1);
        assertEquals(StatutReservation.DISPONIBLE, resSuivante.statut());
        assertEquals(LocalDate.of(2026, 12, 1), resSuivante.dateLimiteRetrait());
    }

    private static final class HorlogeFixable extends Clock {
        private static final ZoneId ZONE = ZoneId.of("Europe/Paris");
        private LocalDate dateCourante;

        HorlogeFixable(LocalDate dateInitiale) {
            this.dateCourante = dateInitiale;
        }

        void fixerDate(LocalDate nouvelleDate) {
            this.dateCourante = nouvelleDate;
        }

        @Override
        public ZoneId getZone() {
            return ZONE;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return dateCourante.atStartOfDay(ZONE).toInstant();
        }
    }
}
