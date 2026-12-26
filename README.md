# Suivi de l'évolution du chiffre d'affaires – test technique RedBoost

Mini-application web (Spring Boot + Angular) qui affiche le chiffre d'affaires de 6 entrepreneurs à trois étapes d'un programme (départ, mi-parcours, fin) et calcule l'évolution en % pour chacun et pour l'ensemble du groupe. Montants en TND.

## Lancer le projet

Prérequis : Java 17 ou plus, Maven, Node.js 18.19+ (ou 20+).

**1. Backend (http://localhost:8080)**

```bash
cd backend
mvn spring-boot:run
```

Tests : `mvn test`

**2. Frontend (http://localhost:4200)**

```bash
cd frontend
npm install
npm start
```

Ouvrir http://localhost:4200. L'interface est pensée pour un écran de 360 px de large (testé avec les outils de développement du navigateur) ; au-delà de 720 px, la liste devient un tableau.

API : `GET /api/entrepreneurs` renvoie les entrepreneurs, leur évolution, les remarques et l'évolution du groupe.

## Choix de calcul

**Évolution d'un entrepreneur** = (fin − départ) ÷ départ × 100, arrondie à 2 décimales.

| Entrepreneur | Départ | Mi-parcours |    Fin |          Évolution départ → fin | Remarque                          |
| ------------ | -----: | ----------: | -----: | ------------------------------: | --------------------------------- |
| E1           |  1 200 |       1 800 |  2 600 |                   **+116,67 %** | –                                 |
| E2           |    800 |         800 |      – |              **non calculable** | fin manquante                     |
| E3           |      0 |         500 |  1 500 | **non calculable (+1 500 TND)** | départ à 0                        |
| E4           |  3 000 |           – |  3 600 |                    **+20,00 %** | mi-parcours manquante, sans effet |
| E5           |    500 |         450 |    400 |                    **−20,00 %** | baisse                            |
| E6           |  1 000 |       1 500 | 15 000 |                 **+1 400,00 %** | valeur atypique                   |

**Données manquantes ou atypiques**

- **E2 – fin manquante.** Je ne remplace pas la valeur manquante (pas de « dernière valeur connue » ni de 0), car cela fausserait le résultat. Le pourcentage final est « n/d ». À titre indicatif seulement, l'application affiche l'évolution provisoire départ → mi-parcours (0 %), clairement étiquetée comme telle.
- **E3 – départ à 0.** Le pourcentage est mathématiquement indéfini (division par zéro). J'affiche « n/d » et l'écart en valeur absolue (+1 500 TND). E3 reste dans le calcul du groupe, qui utilise des sommes et n'est donc pas affecté par un départ à 0.
- **E4 – mi-parcours manquante.** L'évolution départ → fin ne dépend pas de la mi-parcours : elle est calculée, avec une remarque.
- **E6 – valeur atypique.** +1 400 % (la fin est 10 fois la mi-parcours) fait penser à une erreur de saisie (par exemple 1 500 → 15 000). Je ne corrige pas la donnée : je la signale (seuil configurable, 500 % par défaut dans `application.properties`) et je montre le résultat du groupe avec et sans cette valeur.

**Évolution du groupe** = (Σ fins − Σ départs) ÷ Σ départs, calculée sur les entrepreneurs qui ont un départ **et** une fin (E1, E3, E4, E5, E6). E2 est exclu : inclure son départ sans sa fin ferait baisser artificiellement le résultat.

| Périmètre                   | Σ départs | Σ fins |     Évolution |
| --------------------------- | --------: | -----: | ------------: |
| Groupe (E1, E3, E4, E5, E6) |     5 700 | 23 100 | **+305,26 %** |
| Groupe sans E6 (atypique)   |     4 700 |  8 100 |  **+72,34 %** |

J'ai choisi la méthode des sommes plutôt que la moyenne des pourcentages individuels : la moyenne est inutilisable ici (E3 n'a pas de pourcentage, E6 la tire fortement vers le haut) et donne la même importance à un entrepreneur à 500 TND et à un autre à 3 000 TND.

## Choix techniques

- **Backend** : Spring Boot 3 (Java 17). La logique de calcul est dans `RevenueCalculator`, une classe sans dépendance Spring, donc simple à tester. Les montants sont des `BigDecimal` (pas de `double` pour de l'argent). Les données de l'énoncé sont dans `data/entrepreneurs.json` : pas de base de données pour ce test, la source de données est isolée dans `EntrepreneurRepository` et pourrait être remplacée par JPA/MySQL.
- **CORS** : seule l'origine `http://localhost:4200` est autorisée, en lecture (GET).
- **Frontend** : Angular 18, composants standalone, signaux. Une seule requête HTTP ; le calcul reste côté serveur (une seule source de vérité).
- **Interface** : mobile d'abord. Cartes à 360 px, tableau à partir de 720 px. Les évolutions sont lisibles sans la couleur (signe, texte « n/d », remarques écrites). Formats français (espaces, virgule).

## Limites

- Données figées dans un fichier JSON (pas d'ajout ni de modification depuis l'interface).
- Pas d'authentification (hors périmètre du test).
- Le seuil « atypique » (500 %) est un choix arbitraire, configurable.
- Pas de tests automatisés côté Angular.

## Utilisation de l'IA

- J'ai réalisé l'application à partir d'un projet vide, créé et organisé ses fichiers, et développé le backend Spring Boot (Java 17) ainsi que le frontend Angular 18.
- Le backend lit les données des six entrepreneurs depuis un fichier JSON et les expose via l'API `GET /api/entrepreneurs`.
- J'ai implémenté les calculs des évolutions individuelles et du groupe, ainsi que la gestion des données manquantes, des départs à zéro et des valeurs atypiques.
- Le frontend récupère les résultats de l'API et les affiche sous forme de cartes sur mobile et de tableau sur les écrans plus larges, avec les remarques et les états de chargement ou d'erreur.
- J'ai écrit les tests automatisés du backend : tests des calculs et test de l'API. Il n'y a pas de tests automatisés côté Angular.
- J'ai géré le projet et ses versions avec Git.
- J'ai utilisé Claude (Anthropic) uniquement comme aide pour certaines fonctions de code ; la création et l'organisation du projet, son intégration et les tests ont été réalisés par moi-même.
