Reproduction de l'issue Grails 7 (Flush + Transaction) - Issue 15224

Ce depot illustre la reproduction et la resolution decrites dans le commentaire de l'issue Apache Grails :

- Lien : https://github.com/apache/grails-core/issues/15224#issuecomment-3555150346
- Version Grails utilisee : 7.0.2
- Date : 2025-11-20

## Objectif

Creer une association entre `Utilisateur` et `Role` en utilisant un transaction `Domain.withNewTransaction{}`.

## Structure du projet

### Structure du projet

- Application : `flushtransactiongrails702`
- Package des domaines : `org.github.noirtam.grails.issues15224`

### Domaines presents

- `Utilisateur` (id par sequence)
- `Role` (id par sequence)
- `UtilisateurRole` (cle composite `utilisateur` + `role`)

```mermaid
erDiagram
  UTILISATEUR ||--o{ UTILISATEUR_ROLE : "a"
  ROLE ||--o{ UTILISATEUR_ROLE : "a"
  UTILISATEUR {
    Long id
    String username
  }
  ROLE {
    Long id
    String authority
  }
  UTILISATEUR_ROLE {
    Long utilisateur_id
    Long role_id
  }
```

### Fichiers cles

- grails-app/domain/org/github/noirtam/grails/issues15224/Utilisateur.groovy
- grails-app/domain/org/github/noirtam/grails/issues15224/Role.groovy
- grails-app/domain/org/github/noirtam/grails/issues15224/UtilisateurRole.groovy
- grails-app/init/flushtransactiongrails702/BootStrap.groovy

## Exécution des tests manuels

```
class BootStrap {
    def init = {
        Utilisateur.withNewTransaction {
            if (Utilisateur.countByUsername("test") == 0) {
                println("Creation utilisateur")
                Role roleAdmin = new Role(authority:"ROLE_ADMIN").save(flush: true, failOnError: true)
                Utilisateur userAdmin = new Utilisateur(username: "test", password: "test", email: "test@domain.fr").save(flush: true, failOnError: true)
                new UtilisateurRole(utilisateur: userAdmin, role: roleAdmin).save(flush: true, failOnError: true)
            }
        }
    }
}
```

1) Demarrer : `./gradlew bootRun` : ✅
2) Ajout du `static mapping` pour les sequences dans `Utilisateur` et `Role` : ✅
```
static mapping = { id generator: 'sequence' }
```
3) Essaie avec une base postgresql pour reproduire l'environnement d'origine : ✅
4) Modification du domain `UtilisateurRole` pour reprendre le code initialisé à l'origine par spring-security : ❌
```groovy
static constraints = {
        role validator: { Role r, UtilisateurRole ur ->
            if (ur.utilisateur?.id) {
                UtilisateurRole.withNewSession {
                    if (UtilisateurRole.exists(ur.utilisateur.id, r.id)) {
                        return ['userRole.exists']
                    }
                }
            }
        }
    }

    static boolean exists(long utilisateurId, long roleId) {
        criteriaFor(utilisateurId, roleId).count()
    }

    private static DetachedCriteria criteriaFor(long utilisateurId, long roleId) {
        UtilisateurRole.where {
            utilisateur == Utilisateur.load(utilisateurId) &&
                    role == Role.load(roleId)
        }
    }
```

## References

- Issue : https://github.com/apache/grails-core/issues/15224
- Commentaire : https://github.com/apache/grails-core/issues/15224#issuecomment-3555150346
- GORM mapping : https://gorm.grails.org/latest/hibernate/manual/#ormdsl