# Guide touristique REST avec LangChain4j et Gemini

Application REST Jakarta EE qui retourne, sous forme de document JSON, des informations touristiques sur une ville ou un pays. Les informations sont produites par le LLM Gemini, appelé avec LangChain4j.

- **Auteur** : Othmane ABIDI
- **Type de projet** : Jakarta EE (REST, pas d'interface web), empaqueté en `war`
- **Serveur d'application** : Payara 7
- **Java** : 25
- **LangChain4j** : 1.22.0 (module Gemini : 1.22.0-beta32)
- **Modèle** : `gemini-3.5-flash-lite`

## Sommaire

1. [Fonctionnement](#fonctionnement)
2. [Captures d'écran](#captures-décran)
3. [Résultats des tests](#résultats-des-tests)
4. [Exemples de requêtes](#exemples-de-requêtes)
5. [Prérequis et lancement](#prérequis-et-lancement)
6. [Structure du projet](#structure-du-projet)
7. [Choix techniques](#choix-techniques)
8. [Limites connues](#limites-connues)

## Fonctionnement

L'application expose un endpoint en lecture (`GET`) :

```text
GET /<context-path>/api/guide/lieu/{ville_ou_pays}
```

Pour un lieu donné, le LLM indique les 2 principaux endroits à visiter et le prix moyen d'un repas dans la devise du pays. La réponse a toujours ce format :

```json
{
  "ville_ou_pays": "nom de la ville ou du pays",
  "endroits_a_visiter": ["endroit 1", "endroit 2"],
  "prix_moyen_repas": "<prix> <devise du pays>"
}
```

Cheminement d'une requête :

1. Le client envoie `GET .../api/guide/lieu/Maroc`.
2. `GuideTouristiqueResource` (JAX-RS) lit le paramètre d'URL avec `@PathParam`.
3. La ressource appelle `LlmClient`, un bean CDI injecté avec `@Inject`.
4. `LlmClient` utilise l'interface `GuideTouristique`, dont LangChain4j fournit l'implémentation, pour envoyer le lieu à Gemini avec un message système en français.
5. La réponse JSON du LLM est renvoyée au client avec le code `200 OK` et le type `application/json`.

## Captures d'écran

Les captures sont rangées dans `docs/captures/`.

### 1. Paramètre d'URL avec `@PathParam`

La ressource d'exemple `HelloResource` lit le nom donné dans l'URL : `.../api/hello-world/personnes/Othmane` répond `Hello, Othmane`.

![Ressource d'exemple avec PathParam](docs/captures/01-hello-personne.png)

### 2. Type de retour `Response` : erreur 500 volontaire

Avec le type `Response`, la méthode peut choisir le code HTTP. Ici, elle renvoie volontairement une erreur serveur (`Internal Server Error`) avec un message de test, pour vérifier que le client reçoit bien le statut voulu.

![Erreur 500 volontaire avec Response](docs/captures/02-hello-erreur-500.png)

### 3. Classe `LlmClient`

La classe lit la variable d'environnement `GEMINI_KEY`, crée le `ChatModel` Gemini et construit l'assistant avec `AiServices`. Elle est de portée `@ApplicationScoped`.

![Code de la classe LlmClient](docs/captures/03-llmclient.png)

### 4. Test avec un nom sans sens : `gantboxe`

Le LLM ne trouve pas de lieu correspondant et recopie les exemples du format demandé (« endroit 1 », « endroit 2 »), avec un prix inventé (20 EUR).

![Test avec gantboxe](docs/captures/04-test-gantboxe.png)

### 5. Test avec un nom inexistant : `mfoeqwvj`

Le LLM invente une réponse (« Lieu inconnu 1 », « Lieu inconnu 2 », « 0 EUR ») au lieu de signaler une erreur. Le code HTTP reste `200`.

![Test avec mfoeqwvj](docs/captures/05-test-mfoeqwvj.png)

### 6. Test avec une ville réelle : `Casablanca`

La réponse respecte le format JSON demandé : nom du lieu, deux endroits à visiter et un prix moyen de repas en dirhams (MAD).

![Test avec Casablanca](docs/captures/06-test-casablanca.png)

## Résultats des tests

| Requête | Résultat | Évaluation |
|---|---|---|
| `Maroc` | `200 OK`, JSON : place Jemaa el-Fna, jardin Majorelle, 70 MAD | Conforme et plausible |
| `Casablanca` | JSON : Mosquée Hassan II, une corniche de la ville, 100 MAD | Conforme et plausible |
| `Albanie` | JSON : Riviera albanaise (texte mal formé) et Theth, 1000 ALL | Format correct, contenu à vérifier |
| `gantboxe` | « endroit 1 », « endroit 2 », 20 EUR | Le LLM recopie le gabarit du prompt |
| `mfoeqwvj` | « Lieu inconnu 1 », « Lieu inconnu 2 », 0 EUR | Le LLM invente une réponse |

Le contenu généré varie d'un appel à l'autre : par exemple, le second endroit à visiter pour Casablanca n'est pas toujours le même.

## Exemples de requêtes

Le `<context-path>` est le nom du fichier `war` avec sa version, ici `tp3-rest-ABIDI-Othmane-1.0-SNAPSHOT`.

### Un pays

```bash
curl http://localhost:8080/tp3-rest-ABIDI-Othmane-1.0-SNAPSHOT/api/guide/lieu/Maroc
```

Réponse (`200 OK`, `Content-Type: application/json`) :

```json
{
  "ville_ou_pays": "Maroc",
  "endroits_a_visiter": ["La place Jemaa el-Fna à Marrakech", "Le jardin Majorelle"],
  "prix_moyen_repas": "70 MAD"
}
```

### Une ville

```bash
curl http://localhost:8080/tp3-rest-ABIDI-Othmane-1.0-SNAPSHOT/api/guide/lieu/Casablanca
```

```json
{
  "ville_ou_pays": "Casablanca",
  "endroits_a_visiter": ["La Mosquée Hassan II", "La Corniche de Ain Diab"],
  "prix_moyen_repas": "100 MAD"
}
```

Sous PowerShell, utiliser `curl.exe` (et non `curl`, qui est un alias de `Invoke-WebRequest`).

## Prérequis et lancement

- JDK 25 et Maven (le wrapper `mvnw` est fourni).
- Payara 7 configuré dans l'IDE (IntelliJ IDEA), avec la configuration d'exécution qui déploie le `war`.
- Une clé d'API Gemini dans la variable d'environnement `GEMINI_KEY`, visible par Payara. Si la variable est créée après le démarrage de l'IDE, redémarrer l'IDE, ou la définir dans les variables d'environnement de la configuration d'exécution. La clé n'est jamais écrite dans le dépôt.

Lancement :

1. Cloner le dépôt et l'ouvrir dans l'IDE.
2. Lancer la configuration d'exécution : Payara démarre et déploie l'application.
3. Appeler l'URL de la ressource, par exemple `http://localhost:8080/<context-path>/api/guide/lieu/Nice`.

La racine du contexte renvoie une erreur 404, ce qui est normal : l'application n'a pas de page HTML, seules les URLs `/api/...` répondent.

Compilation seule : `./mvnw clean package` (génère le `war` dans `target/`).

## Structure du projet

```text
.
├── pom.xml
└── src/main/java/ma/emsi/abidi/tp3restabidiothmane/
    ├── RestConfiguration.java          # @ApplicationPath("/api") : racine des URLs REST
    ├── HelloResource.java              # ressource d'exemple JAX-RS (@PathParam, Response)
    ├── resource/
    │   └── GuideTouristiqueResource.java   # endpoint GET /api/guide/lieu/{ville_ou_pays}
    └── llm/
        ├── GuideTouristique.java       # interface du service IA (message système)
        └── LlmClient.java              # bean CDI qui crée le modèle Gemini
```

| Classe | Rôle |
|---|---|
| `RestConfiguration` | Configure l'application REST et fixe la racine `/api` des URLs. |
| `HelloResource` | Petite ressource qui illustre `@PathParam` et le type de retour `Response` (statut 200, erreur 500). |
| `GuideTouristiqueResource` | Ressource REST du guide : lit le lieu dans l'URL, appelle `LlmClient`, renvoie le JSON. |
| `GuideTouristique` | Interface Java implémentée par LangChain4j ; `@SystemMessage` définit le rôle de guide touristique et le format JSON exact. |
| `LlmClient` | Bean `@ApplicationScoped` qui lit `GEMINI_KEY`, construit le `ChatModel` Gemini et l'assistant avec `AiServices`. |

## Choix techniques

- **`dependencyManagement`** : les versions de `langchain4j` et de `langchain4j-google-genai` sont déclarées une seule fois dans `<dependencyManagement>` du `pom.xml`, et les dépendances de `<dependencies>` n'ont plus de balise `<version>`.
- **Message système** : écrit en français, il demande 2 endroits à visiter et le prix moyen d'un repas, impose le format JSON ci-dessus et interdit les balises Markdown.
- **`ResponseFormat.JSON`** : le modèle est configuré pour répondre en JSON, afin que la réponse puisse être traitée par un autre programme sans nettoyage.
- **Pas de mémoire de conversation** : chaque requête REST est indépendante, donc le service est sans état et une seule instance du modèle est partagée par toutes les requêtes.
- **Clé d'API dans l'environnement** : lue avec `System.getenv("GEMINI_KEY")`, jamais stockée dans le code.
- **Température 0,3** : pour des réponses plus stables.

## Limites connues

- **Lieux inexistants** : pour un nom qui n'existe pas (par exemple `mfoeqwvj`), le LLM ne renvoie pas d'erreur : il invente une réponse (« Lieu inconnu 1 », « 0 EUR ») avec un code `200`. L'application ne vérifie pas l'existence du lieu.
- **Fiabilité du contenu** : endroits et prix sont des estimations générées par le modèle, sans source ni garantie d'exactitude.
- **Latence et quota** : chaque requête appelle l'API Gemini ; les temps de réponse (quelques secondes) et les quotas de l'API s'appliquent.
- **Gestion d'erreurs** : si l'appel au LLM échoue, le serveur renvoie une erreur 500 générique ; il n'y a pas encore de message d'erreur JSON dédié.
