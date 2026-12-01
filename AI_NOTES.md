# AI_NOTES

Nom :
Outil(s) d'IA utilisé(s) : Copilot / ChatGPT / autre :

Pour chaque ticket, notez les prompts importants, ce que vous avez gardé, ce que vous
avez rejeté ou modifié, et pourquoi. Quelques lignes suffisent : on cherche vos
décisions, pas un roman.

## MED-201 - La pénalité de Mme Lefèvre

**Étape 1 (tests à partir du code)**
- Prompt :
- Résultat des tests :

**Étape 2 (tests à partir de la spécification)**
- Prompt :
- Résultat des tests :

**Pourquoi les tests de l'étape 1 étaient verts :**

## MED-202 - Mesurer la force des tests

| | Avant | Après |
|---|---|---|
| Couverture de lignes | 74 % | 74 % |
| Score de mutation | 70 % | 73 % |

**Mutants survivants**

| Classe, ligne | Mutant | Tué par quel test, ou pourquoi il ne peut pas l'être |
|---|---|---|
| EmpruntRepositoryEnMemoire, ligne 29 | replaced boolean return with true | Tué par le_quota_d_un_adherent_n_impacte_pas_les_autres_adherents (ServiceEmpruntTest), qui met en jeu deux adhérents différents. |
| CalculateurPenalites, ligne 29 | changed conditional boundary  | **Impossible à tuer (mutant équivalent) :** pour joursFacturables == 0, le calcul suivant fait tarif * 0, ce qui donne aussi 0.00. Les deux versions renvoient toujours le même résultat. |
| CalculateurPenalites, ligne 40 | Replaced long addition with subtraction | Éliminé en retirant le + 1 erroné . |

**Test proposé par l'IA, modifié ou rejeté :**
- **Test rejeté :** Un test avec exactement 3 jours de retard proposé pour tuer le mutant de la ligne 29 (<= 0 en < 0).
- **Pourquoi :** Ce cas était deja couvert, et 0 * tarif vaut toujours 0.00.

## MED-203 - Les réservations

**Cas listés sans IA**

| Règle | Cas | Type (nominal, limite, erreur) |
|---|---|---|
| | | |

**Comparaison avec les tests générés par l'IA**
- Trouvés par l'IA, pas par moi :
- Trouvés par moi, pas par l'IA :
- Règles supposées par l'IA, absentes de la spécification :

**Décisions validées par Nadia**

| Question posée | Réponse de Nadia |
|---|---|
| | |

## MED-204 - Quality gate de mutation

- Score mesuré :
- Seuil choisi, et pourquoi :
- Score de la Pull Request de preuve :

## MED-205 (bonus) - Revue par Copilot

- Sans instructions, Copilot a trouvé / manqué :
- Avec instructions, Copilot a trouvé / manqué :
- Deux revues de la même Pull Request donnent-elles les mêmes remarques ?
- Une approbation de Copilot doit-elle compter pour merger ? Ma position :
