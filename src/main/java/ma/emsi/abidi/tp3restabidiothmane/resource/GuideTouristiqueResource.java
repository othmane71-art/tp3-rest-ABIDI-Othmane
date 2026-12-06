package ma.emsi.abidi.tp3restabidiothmane.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import ma.emsi.abidi.tp3restabidiothmane.llm.LlmClient;

/**
 * Ressource REST du guide touristique.
 */
@Path("/guide")
public class GuideTouristiqueResource {

    @Inject
    private LlmClient llmClient;

    /**
     * Retourne les principaux endroits à visiter dans une ville ou un pays,
     * sous forme de document JSON fourni par le LLM.
     *
     * @param villeOuPays le nom de la ville ou du pays sur lequel on veut des informations
     * @return une réponse HTTP 200 dont le corps est le JSON du LLM
     */
    @GET
    @Path("lieu/{ville_ou_pays}")
    @Produces("application/json")
    public Response endroitsDeVisite(@PathParam("ville_ou_pays") String villeOuPays) {
        String reponseJson = llmClient.guide(villeOuPays);
        return Response.ok(reponseJson).build();
    }
}