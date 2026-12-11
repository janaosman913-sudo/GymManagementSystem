/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gymmembershipmangmentsystem.admin.auth;

/**
 *
 * @author user
 */
public class AuthContext {
    private Role currentRole;

    public AuthContext(Role initialRole) {
        this.currentRole = initialRole == null ? Role.VIEWER : initialRole;
    }

    public Role getCurrentRole() {
        return currentRole;
    }

    public void setCurrentRole(Role currentRole) {
        this.currentRole = currentRole;
    }

    public boolean canManageAdminData() {
        return currentRole == Role.ADMIN;
    }

    public void requireAdmin(String actionName) {
        if (!canManageAdminData()) {
            throw new SecurityException(
                "Unauthorized: Role '" + currentRole + "' is not permitted to perform '" + actionName + "'."
            );
        }
    }
}