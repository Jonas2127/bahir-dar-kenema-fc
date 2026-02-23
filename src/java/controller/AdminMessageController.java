package controller;

import entity.ContactMessage;
import facade.ContactMessageFacade;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.ejb.EJB;
import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

/**
 * AdminMessagesController - Handles contact messages in admin panel
 */
@Named("adminMessagesController")
@SessionScoped
public class AdminMessageController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private ContactMessageFacade contactMessageFacade;

    private ContactMessage selectedMessage;

    /**
     * Get all contact messages
     */
    public List<ContactMessage> getMessages() {
        try {
            return contactMessageFacade.findAll();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * Get selected message
     */
    public ContactMessage getSelectedMessage() {
        return selectedMessage;
    }

    /**
     * Set selected message and mark as read
     */
    public void setSelectedMessage(ContactMessage message) {
        this.selectedMessage = message;
        if (message != null && !message.getIsRead()) {
            message.setIsRead(true);
            try {
                contactMessageFacade.edit(message);
            } catch (Exception e) {
                // Ignore
            }
        }
    }

    /**
     * Delete a message
     */
    public void deleteMessage(ContactMessage message) {
        try {
            contactMessageFacade.remove(message);
            addSuccessMessage("Message deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting message: " + e.getMessage());
        }
    }

    /**
     * Get count of unread messages
     */
    public long getUnreadCount() {
        try {
            return contactMessageFacade.countUnread();
        } catch (Exception e) {
            return 0;
        }
    }

    private void addSuccessMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", message));
    }

    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }
}
