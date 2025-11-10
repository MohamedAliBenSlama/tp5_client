

import java.util.Properties;
import javax.naming.Context;
import javax.naming.InitialContext;
import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;

public class BanqueClient {

    public static void main(String[] args) {
        Context ctx = null;
        try {
            // a. Récupérer les propriétés de l'annuaire JNDI
            Properties props = new Properties();
            props.load(BanqueClient.class.getResourceAsStream("/jndi.properties"));
            
            ctx = new InitialContext(props);
            System.out.println("Annuaire JNDI initialisé.");

            // b. Récupérer la référence de l'objet distant dans l'annuaire
            Object ref = ctx.lookup("BanqueService");
            System.out.println("Référence distante récupérée.");

            // c. Convertir la référence vers IBanqueRemote (création du stub)
            IBanqueRemote banque = IBanqueRemoteHelper.narrow((org.omg.CORBA.Object) ref);
            System.out.println("Stub CORBA créé avec succès.");

            // d. Appel à distance des méthodes du serveur
            System.out.println("\n---- Test des Méthodes Distantes ----");

            // Créer un nouveau compte
            corbaBanque.Compte compte = new corbaBanque.Compte(1, 1000.0f);
            banque.creerCompte(compte);
            
            // Obtenir les informations du compte
            corbaBanque.Compte monCompte = banque.getCompte(1);
            System.out.println("Solde initial = " + monCompte.solde + " €");

            // Faire un versement
            banque.verser(300.0f, 1);
            monCompte = banque.getCompte(1);
            System.out.println("Après versement de 300€ → Nouveau solde = " + monCompte.solde + " €");

            // Faire un retrait
            banque.retirer(150.0f, 1);
            monCompte = banque.getCompte(1);
            System.out.println("Après retrait de 150€ → Nouveau solde = " + monCompte.solde + " €");

            // Afficher tous les comptes
            System.out.println("\nListe de tous les comptes :");
            corbaBanque.Compte[] comptes = banque.getComptes();
            for (corbaBanque.Compte c : comptes) {
                System.out.println("Compte " + c.code + " : " + c.solde + " €");
            }

        } catch (Exception e) {
            System.out.println("Erreur côté Client : " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (ctx != null) {
                    ctx.close();
                    System.out.println("Contexte JNDI fermé.");
                }
            } catch (Exception e) {
                System.out.println("Erreur lors de la fermeture du contexte : " + e.getMessage());
            }
        }
    }
}
