package ma.emsi.abidi.tp3restabidiothmane;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;

@Path("/hello-world")
public class HelloResource {

    @GET
    @Path("personnes/{nom}")
    @Produces("text/plain")
    public Response hello(@PathParam("nom") String nom) {
        return Response.ok("Hello, " + nom).build();
        /*return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Test erreur pour " + nom + "Apres modif de return RESPONSE")
                .build();

         */
    }
}