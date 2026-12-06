package ma.emsi.abidi.tp3restabidiothmane.llm;

import dev.langchain4j.service.SystemMessage;

/**
 * Interface du service IA : LangChain4j en fournit l'implémentation.
 * La méthode envoie le nom d'un lieu au LLM et reçoit sa réponse sous forme de texte JSON.
 */
public interface GuideTouristique {

    @SystemMessage("""
            Tu es un guide touristique. L'utilisateur te donne le nom d'une ville ou d'un pays.
            Tu indiques les 2 principaux endroits à visiter dans ce lieu, ainsi que le prix moyen
            d'un repas dans la devise du pays.
            Tu réponds uniquement en français, avec un document JSON valide, sans aucun texte avant
            ou après et sans balises de code Markdown.
            Le JSON doit avoir exactement ce format :
            {
              "ville_ou_pays": "nom de la ville ou du pays",
              "endroits_a_visiter": ["endroit 1", "endroit 2"],
              "prix_moyen_repas": "<prix> <devise du pays>"
            }
            """)
    String guide(String villeOuPays);
}