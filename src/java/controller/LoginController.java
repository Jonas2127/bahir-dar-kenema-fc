package controller;

import entity.AdminUser;
import entity.SiteUser;
import facade.AdminUserFacade;
import facade.SiteUserFacade;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import javax.ejb.EJB;
import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

/**
 * LoginController - Handles admin and site user login/logout
 */
@Named("loginController")
@SessionScoped
public class LoginController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private AdminUserFacade adminUserFacade;
    
    @EJB
    private SiteUserFacade siteUserFacade;

    // Admin login fields
    private String adminUsername;
    private String adminPassword;
    private AdminUser loggedInAdmin;

    // Site user login fields
    private String userEmail;
    private String userPassword;
    private SiteUser loggedInUser;

    // ============================================
    // ADMIN LOGIN/LOGOUT
    // ============================================

    public void adminLogin() {
        if (adminUsername == null || adminUsername.isEmpty() || 
            adminPassword == null || adminPassword.isEmpty()) {
            addErrorMessage("Please enter username and password");
            return;
        }

        String passwordHash = hashPassword(adminPassword);
        AdminUser admin = adminUserFacade.login(adminUsername, passwordHash);

        if (admin != null) {
            loggedInAdmin = admin;
            admin.setLastLogin(new Date());
            adminUserFacade.edit(admin);
            clearAdminFields();
            
            try {
                FacesContext.getCurrentInstance().getExternalContext()
                    .redirect(FacesContext.getCurrentInstance().getExternalContext()
                        .getRequestContextPath() + "/admin/dashboard.xhtml");
            } catch (Exception e) {
                addErrorMessage("Error redirecting to dashboard");
            }
        } else {
            addErrorMessage("Invalid username or password");
        }
    }

    public String adminLogout() {
        loggedInAdmin = null;
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login?faces-redirect=true";
    }

    public boolean isAdminLoggedIn() {
        return loggedInAdmin != null;
    }

    public AdminUser getLoggedInAdmin() {
        return loggedInAdmin;
    }


    // ============================================
    // SITE USER LOGIN/LOGOUT
    // ============================================

    public void userLogin() {
        if (userEmail == null || userEmail.isEmpty() || 
            userPassword == null || userPassword.isEmpty()) {
            addErrorMessage("Please enter email and password");
            return;
        }

        String passwordHash = hashPassword(userPassword);
        SiteUser user = siteUserFacade.login(userEmail, passwordHash);

        if (user != null) {
            loggedInUser = user;
            clearUserFields();
            
            try {
                FacesContext.getCurrentInstance().getExternalContext()
                    .redirect(FacesContext.getCurrentInstance().getExternalContext()
                        .getRequestContextPath() + "/index.xhtml");
            } catch (Exception e) {
                addErrorMessage("Error redirecting");
            }
        } else {
            addErrorMessage("Invalid email or password");
        }
    }

    public String userLogout() {
        loggedInUser = null;
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/index?faces-redirect=true";
    }

    public boolean isUserLoggedIn() {
        return loggedInUser != null;
    }

    public SiteUser getLoggedInUser() {
        return loggedInUser;
    }

    // ============================================
    // UTILITY METHODS
    // ============================================

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }

    private void clearAdminFields() {
        adminUsername = null;
        adminPassword = null;
    }

    private void clearUserFields() {
        userEmail = null;
        userPassword = null;
    }

    // ============================================
    // GETTERS AND SETTERS
    // ============================================

    public String getAdminUsername() {
        return adminUsername;
    }

    public void setAdminUsername(String adminUsername) {
        this.adminUsername = adminUsername;
    }

    public String getAdminPassword() {
        return adminPassword;
    }

    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    // Alias methods for simpler binding
    public String getUsername() {
        return adminUsername;
    }

    public void setUsername(String username) {
        this.adminUsername = username;
    }

    public String getPassword() {
        return adminPassword;
    }

    public void setPassword(String password) {
        this.adminPassword = password;
    }
}
