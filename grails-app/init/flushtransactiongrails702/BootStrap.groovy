package flushtransactiongrails702

import org.github.noirtam.grails.issues15224.Role
import org.github.noirtam.grails.issues15224.Utilisateur
import org.github.noirtam.grails.issues15224.UtilisateurRole

class BootStrap {

    def init = {
        Utilisateur.withNewTransaction {
            if (Utilisateur.countByUsername("test") == 0) {
                println("Création utilisateur")
                Role roleAdmin = new Role(authority:"ROLE_ADMIN").save(flush: true, failOnError: true)
                Utilisateur userAdmin = new Utilisateur(username: "test", password: "test", email: "test@domain.fr").save(flush: true, failOnError: true)
                new UtilisateurRole(utilisateur: userAdmin, role: roleAdmin).save(flush: true, failOnError: true)
            }
        }
    }

    def destroy = {
    }

}
