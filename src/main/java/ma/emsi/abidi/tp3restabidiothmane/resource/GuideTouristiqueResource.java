package ma.emsi.abidi.tp3restabidiothmane.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;

/**
 * Ressource REST du guide touristique.
 */
@Path("/guide")
public class GuideTouristiqueResource {

    /**
     * Retourne les principaux endroits à visiter dans une ville ou un pays.
     * Pour le moment, retourne seulement la valeur du paramètre.
     *
     * @param villeOuPays le nom de la ville ou du pays sur lequel on veut des informations
     * @return la valeur du paramètre
     */
    @GET
    @Path("lieu/{ville_ou_pays}")
    @Produces("application/json")
    public String endroitsDeVisite(@PathParam("ville_ou_pays") String villeOuPays) {
        return villeOuPays;
    }
}