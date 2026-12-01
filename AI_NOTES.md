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
| Couverture de lignes | | |
| Score de mutation | | |

**Mutants survivants**

| Classe, ligne | Mutant | Tué par quel test, ou pourquoi il ne peut pas l'être |
|---|---|---|
| | | |

**Test proposé par l'IA, modifié ou rejeté :**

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
