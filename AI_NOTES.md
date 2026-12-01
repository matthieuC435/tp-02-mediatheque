# AI_NOTES

Nom : Caillibot matthieu
Outil(s) d'IA utilisé(s) : Gemini

Pour chaque ticket, notez les prompts importants, ce que vous avez gardé, ce que vous
avez rejeté ou modifié, et pourquoi. Quelques lignes suffisent : on cherche vos
décisions, pas un roman.

## MED-201 - La pénalité de Mme Lefèvre

**Étape 1 (tests à partir du code)**
- Prompt : Voici une classe Java, peut tu m'écrire différent test pour cette classe en utilisant le framework Junit ?
- Résultat des tests : 2 test ajouter,  Tests run: 20, Failures: 0, Errors: 0, Skipped: 0, SUCCESS

**Étape 2 (tests à partir de la spécification)**
- Prompt : Voici un fichier de spécification d'un projet java ainsi que le constructeur et la fonction 'calculer' de cette classe, peux tu m'écrire des test en JUnit 5 ? 
- Résultat des tests : 2 tests Ajouter : Tests run: 20, Failures: 2, Errors: 0, Skipped: 0 ' expected 0.00 but was .. 

**Pourquoi les tests de l'étape 1 étaient verts :**
Sans spécifications, l'IA s'est basée uniquement sur le code et sa Javadoc et a cru que le jour supplémentaire était voulu et a écrit des tests qui validaient le bug. De plus, le test déjà présent. Sans règles métier, une IA teste uniquement ce que le code fait, et non ce qu'il devrait faire.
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
