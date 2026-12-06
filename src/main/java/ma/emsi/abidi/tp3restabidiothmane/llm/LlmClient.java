package ma.emsi.abidi.tp3restabidiothmane.llm;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Classe métier qui fait le lien avec le LLM Gemini grâce à LangChain4j.
 * Une seule instance est partagée par toutes les requêtes REST.
 */
@ApplicationScoped
public class LlmClient {

    private GuideTouristique guideTouristique;

    @PostConstruct
    public void init() {
        String cle = System.getenv("GEMINI_KEY");
        if (cle == null || cle.isBlank()) {
            throw new IllegalStateException(
                    "La variable d'environnement GEMINI_KEY (clé de l'API Gemini) n'est pas définie.");
        }

        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName("gemini-3.5-flash-lite")
                .temperature(0.3)
                .responseFormat(ResponseFormat.JSON)
                .build();

        this.guideTouristique = AiServices.builder(GuideTouristique.class)
                .chatModel(model)
                .build();
    }

    /**
     * Envoie le nom d'une ville ou d'un pays au LLM et retourne sa réponse (texte JSON).
     */
    public String guide(String villeOuPays) {
        return guideTouristique.guide(villeOuPays);
    }
}