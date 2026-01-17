package org.example;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.jackson.JacksonFeature;

import java.net.URI;

/**
 * Serveur REST pour le service d'absentéisme
 */
public class RestServer {

    // URI de base du serveur REST
    public static final String BASE_URI = "http://localhost:8080/absenteisme/";

    /**
     * Créer et démarrer le serveur HTTP
     */
    public static HttpServer startServer() {
        // Configuration des ressources JAX-RS
        final ResourceConfig config = new ResourceConfig()
                .packages("org.example.service")  // Scanner le package des services
                .register(JacksonFeature.class);   // Support JSON avec Jackson

        // Créer et démarrer le serveur Grizzly
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), config);
    }

    /**
     * Point d'entrée principal
     */
    public static void main(String[] args) {
        try {
            final HttpServer server = startServer();

            System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
            System.out.println("║   SERVICE REST D'ABSENTÉISME - DÉMARRÉ                        ║");
            System.out.println("╚════════════════════════════════════════════════════════════════╝");
            System.out.println("\n📍 URL de base: " + BASE_URI);
            System.out.println("\n📋 Endpoints disponibles:");
            System.out.println("   • GET    " + BASE_URI + "api/students");
            System.out.println("   • GET    " + BASE_URI + "api/students/{cne}");
            System.out.println("   • GET    " + BASE_URI + "api/students/taux/{cne}");
            System.out.println("   • POST   " + BASE_URI + "api/students/add?nom=...&prenom=...&cne=...&niveau=...&heuresAbsence=...");
            System.out.println("   • PUT    " + BASE_URI + "api/students/update/{cne}?...");
            System.out.println("   • DELETE " + BASE_URI + "api/students/delete/{cne}");
            System.out.println("   • GET    " + BASE_URI + "api/students/blacklist?seuil=50");
            System.out.println("\n💡 Appuyez sur Ctrl+C pour arrêter le serveur\n");

            // Garder le serveur en vie
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du démarrage du serveur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

