package org.example.service;

import org.example.model.Student;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service REST pour la gestion de l'absentéisme des étudiants
 * Endpoints: /api/students
 */
@Path("/students")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AbsenteismeResource {

    // Base de données en mémoire (thread-safe)
    private static final Map<String, Student> studentsDB = new ConcurrentHashMap<>();

    static {
        // Initialiser avec des données de test
        initializeTestData();
    }

    private static void initializeTestData() {
        studentsDB.put("CNE001", new Student("CNE001", "Alami", "Ahmed", "L3", 15.0));
        studentsDB.put("CNE002", new Student("CNE002", "Bennani", "Fatima", "L3", 25.0));
        studentsDB.put("CNE003", new Student("CNE003", "Idrissi", "Mohammed", "M1", 8.0));
        studentsDB.put("CNE004", new Student("CNE004", "Tazi", "Sara", "L2", 45.0));
        studentsDB.put("CNE005", new Student("CNE005", "Hassani", "Youssef", "M2", 60.0));
        
        System.out.println("✓ Base de données initialisée avec " + studentsDB.size() + " étudiants");
    }

    /**
     * POST /api/students/add - Ajouter un étudiant
     * Body: {"nom":"...", "prenom":"...", "cne":"...", "niveau":"...", "heuresAbsence":...}
     */
    @POST
    @Path("/add")
    public Response addStudent(
            @QueryParam("nom") String nom,
            @QueryParam("prenom") String prenom,
            @QueryParam("cne") String cne,
            @QueryParam("niveau") String niveau,
            @QueryParam("heuresAbsence") double heuresAbsence) {
        
        try {
            // Validation
            if (cne == null || cne.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("success", false, "message", "CNE est requis"))
                        .build();
            }

            if (studentsDB.containsKey(cne)) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(Map.of("success", false, "message", "Un étudiant avec ce CNE existe déjà"))
                        .build();
            }

            Student student = new Student(cne, nom, prenom, niveau, heuresAbsence);
            studentsDB.put(cne, student);

            System.out.println("✓ Étudiant ajouté: " + student);

            return Response.status(Response.Status.CREATED)
                    .entity(Map.of("success", true, "message", "Étudiant ajouté avec succès", "student", student))
                    .build();

        } catch (Exception e) {
            System.err.println("✗ Erreur lors de l'ajout: " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("success", false, "message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/students/taux/{cne} - Obtenir le taux d'absence d'un étudiant
     */
    @GET
    @Path("/taux/{cne}")
    public Response getTauxAbsence(@PathParam("cne") String cne) {
        try {
            Student student = studentsDB.get(cne);

            if (student == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("success", false, "message", "Étudiant non trouvé"))
                        .build();
            }

            System.out.println("✓ Taux d'absence pour " + cne + ": " + student.getTauxAbsence() + "%");

            return Response.ok()
                    .entity(Map.of(
                            "success", true,
                            "cne", cne,
                            "tauxAbsence", student.getTauxAbsence(),
                            "heuresAbsence", student.getHeuresAbsence()
                    ))
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("success", false, "message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * PUT /api/students/update/{cne} - Mettre à jour un étudiant
     */
    @PUT
    @Path("/update/{cne}")
    public Response updateStudent(
            @PathParam("cne") String cne,
            @QueryParam("nom") String nom,
            @QueryParam("prenom") String prenom,
            @QueryParam("niveau") String niveau,
            @QueryParam("heuresAbsence") Double heuresAbsence) {

        try {
            Student student = studentsDB.get(cne);

            if (student == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("success", false, "message", "Étudiant non trouvé"))
                        .build();
            }

            // Mettre à jour uniquement les champs fournis
            if (nom != null && !nom.trim().isEmpty()) {
                student.setNom(nom);
            }
            if (prenom != null && !prenom.trim().isEmpty()) {
                student.setPrenom(prenom);
            }
            if (niveau != null && !niveau.trim().isEmpty()) {
                student.setNiveau(niveau);
            }
            if (heuresAbsence != null && heuresAbsence >= 0) {
                student.setHeuresAbsence(heuresAbsence);
            }

            System.out.println("✓ Étudiant mis à jour: " + student);

            return Response.ok()
                    .entity(Map.of("success", true, "message", "Étudiant mis à jour", "student", student))
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("success", false, "message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * DELETE /api/students/delete/{cne} - Supprimer un étudiant
     */
    @DELETE
    @Path("/delete/{cne}")
    public Response deleteStudent(@PathParam("cne") String cne) {
        try {
            Student removed = studentsDB.remove(cne);

            if (removed == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("success", false, "message", "Étudiant non trouvé"))
                        .build();
            }

            System.out.println("✓ Étudiant supprimé: " + removed);

            return Response.ok()
                    .entity(Map.of("success", true, "message", "Étudiant supprimé", "student", removed))
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("success", false, "message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/students/blacklist?seuil=50 - Obtenir la liste noire
     */
    @GET
    @Path("/blacklist")
    public Response getBlackList(@QueryParam("seuil") @DefaultValue("50.0") double seuil) {
        try {
            List<Student> blacklist = studentsDB.values().stream()
                    .filter(s -> s.estDansListeNoire(seuil))
                    .sorted()
                    .collect(Collectors.toList());

            System.out.println("✓ Liste noire générée avec seuil " + seuil + "% : " + blacklist.size() + " étudiants");

            return Response.ok()
                    .entity(Map.of(
                            "success", true,
                            "seuil", seuil,
                            "count", blacklist.size(),
                            "students", blacklist
                    ))
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("success", false, "message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/students - Obtenir tous les étudiants
     */
    @GET
    public Response getAllStudents() {
        try {
            List<Student> students = new ArrayList<>(studentsDB.values());
            students.sort(Comparator.comparing(Student::getNom));

            return Response.ok()
                    .entity(Map.of(
                            "success", true,
                            "count", students.size(),
                            "students", students
                    ))
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("success", false, "message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/students/{cne} - Obtenir un étudiant par CNE
     */
    @GET
    @Path("/{cne}")
    public Response getStudent(@PathParam("cne") String cne) {
        try {
            Student student = studentsDB.get(cne);

            if (student == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("success", false, "message", "Étudiant non trouvé"))
                        .build();
            }

            return Response.ok()
                    .entity(Map.of("success", true, "student", student))
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("success", false, "message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }
}

