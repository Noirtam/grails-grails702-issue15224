package org.github.noirtam.grails.issues15224

import grails.gorm.DetachedCriteria

class UtilisateurRole implements Serializable {

    private static final long serialVersionUID = 1
    Utilisateur utilisateur
    Role role

    static mapping = {
        id composite: ['utilisateur', 'role']
        version false
    }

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

}
