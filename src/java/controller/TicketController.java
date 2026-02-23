package controller;

import entity.TicketCategory;
import entity.TicketOrder;
import entity.UpcomingMatch;
import entity.SiteUser;
import facade.TicketCategoryFacade;
import facade.TicketOrderFacade;
import facade.UpcomingMatchFacade;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.faces.view.ViewScoped;

/**
 * TicketController - Manages ticket purchasing for users
 * @author BahirDarKenemaFC
 */
@Named("ticketController")
@ViewScoped
public class TicketController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private UpcomingMatchFacade upcomingMatchFacade;
    
    @EJB
    private TicketCategoryFacade ticketCategoryFacade;
    
    @EJB
    private TicketOrderFacade ticketOrderFacade;

    @Inject
    private SiteUserController siteUserController;

    // Properties
    private List<UpcomingMatch> availableMatches;
    private UpcomingMatch selectedMatch;
    private List<TicketCategory> categories;
    private TicketCategory selectedCategory;
    private Integer selectedCategoryId;
    private int quantity = 1;
    private String lastBookingReference;

    /**
     * Default constructor
     */
    public TicketController() {
        availableMatches = new ArrayList<>();
        categories = new ArrayList<>();
    }

    /**
     * Initialize controller
     */
    @PostConstruct
    public void init() {
        loadAvailableMatches();
    }

    /**
     * Load matches with tickets available
     */
    private void loadAvailableMatches() {
        try {
            if (upcomingMatchFacade != null) {
                availableMatches = upcomingMatchFacade.findWithTicketsAvailable();
                if (availableMatches == null) {
                    availableMatches = new ArrayList<>();
                }
            }
        } catch (Exception e) {
            availableMatches = new ArrayList<>();
        }
    }

    /**
     * Select a match to purchase tickets for
     * @param match The selected match
     */
    public void selectMatch(UpcomingMatch match) {
        this.selectedMatch = match;
        loadCategories();
    }

    /**
     * Load ticket categories for selected match
     */
    private void loadCategories() {
        try {
            if (selectedMatch != null && ticketCategoryFacade != null) {
                categories = ticketCategoryFacade.findAvailableByMatch(selectedMatch.getId());
                if (categories == null) {
                    categories = new ArrayList<>();
                }
            }
        } catch (Exception e) {
            categories = new ArrayList<>();
        }
    }

    /**
     * Clear selection and go back to match list
     */
    public void clearSelection() {
        selectedMatch = null;
        selectedCategory = null;
        selectedCategoryId = null;
        categories = new ArrayList<>();
        quantity = 1;
        lastBookingReference = null;
    }

    /**
     * Calculate total price
     * @return Total price for selected tickets
     */
    public BigDecimal getTotalPrice() {
        // Find selected category by ID if not already set
        if (selectedCategory == null && selectedCategoryId != null) {
            for (TicketCategory cat : categories) {
                if (cat.getId().equals(selectedCategoryId)) {
                    selectedCategory = cat;
                    break;
                }
            }
        }
        if (selectedCategory != null && selectedCategory.getPrice() != null) {
            return selectedCategory.getPrice().multiply(new BigDecimal(quantity));
        }
        return BigDecimal.ZERO;
    }

    /**
     * Purchase tickets
     */
    public void purchaseTickets() {
        // Check if user is logged in
        if (siteUserController == null || siteUserController.getLoggedInUser() == null) {
            addErrorMessage("Please login to purchase tickets");
            return;
        }

        // Find selected category by ID
        if (selectedCategoryId != null) {
            for (TicketCategory cat : categories) {
                if (cat.getId().equals(selectedCategoryId)) {
                    selectedCategory = cat;
                    break;
                }
            }
        }

        // Validate selection
        if (selectedCategory == null) {
            addErrorMessage("Please select a ticket category");
            return;
        }

        if (quantity < 1 || quantity > 10) {
            addErrorMessage("Quantity must be between 1 and 10");
            return;
        }

        // Check availability
        if (selectedCategory.getAvailableSeats() < quantity) {
            addErrorMessage("Not enough seats available. Only " + selectedCategory.getAvailableSeats() + " seats left.");
            return;
        }

        try {
            // Create order
            TicketOrder order = new TicketOrder();
            order.setUser(siteUserController.getLoggedInUser());
            order.setMatch(selectedMatch);
            order.setCategory(selectedCategory);
            order.setQuantity(quantity);
            order.setTotalPrice(getTotalPrice());
            order.setBookingReference(generateBookingReference());
            order.setOrderDate(new Date());
            order.setStatus("CONFIRMED");
            order.setPaymentMethod("CASH");
            order.setCreatedAt(new Date());

            // Save order
            ticketOrderFacade.create(order);

            // Update available seats
            selectedCategory.setAvailableSeats(selectedCategory.getAvailableSeats() - quantity);
            ticketCategoryFacade.edit(selectedCategory);

            lastBookingReference = order.getBookingReference();
            
            // Reset form but keep lastBookingReference for dialog
            selectedCategory = null;
            selectedCategoryId = null;
            quantity = 1;
            loadCategories();

        } catch (Exception e) {
            addErrorMessage("Error purchasing tickets: " + e.getMessage());
        }
    }

    /**
     * Generate unique booking reference
     * @return Booking reference string
     */
    private String generateBookingReference() {
        return "BDK" + System.currentTimeMillis() % 100000000;
    }

    /**
     * Check if user is logged in
     * @return true if user is logged in
     */
    public boolean isUserLoggedIn() {
        return siteUserController != null && siteUserController.getLoggedInUser() != null;
    }

    // Helper methods for messages
    private void addSuccessMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", message));
    }

    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }

    // Getters and Setters
    public List<UpcomingMatch> getAvailableMatches() {
        return availableMatches;
    }

    public void setAvailableMatches(List<UpcomingMatch> availableMatches) {
        this.availableMatches = availableMatches;
    }

    public UpcomingMatch getSelectedMatch() {
        return selectedMatch;
    }

    public void setSelectedMatch(UpcomingMatch selectedMatch) {
        this.selectedMatch = selectedMatch;
    }

    public List<TicketCategory> getCategories() {
        return categories;
    }

    public void setCategories(List<TicketCategory> categories) {
        this.categories = categories;
    }

    public TicketCategory getSelectedCategory() {
        return selectedCategory;
    }

    public void setSelectedCategory(TicketCategory selectedCategory) {
        this.selectedCategory = selectedCategory;
    }

    public Integer getSelectedCategoryId() {
        return selectedCategoryId;
    }

    public void setSelectedCategoryId(Integer selectedCategoryId) {
        this.selectedCategoryId = selectedCategoryId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getLastBookingReference() {
        return lastBookingReference;
    }

    public SiteUserController getSiteUserController() {
        return siteUserController;
    }

    /**
     * Get all ticket orders for admin view
     * @return List of all ticket orders
     */
    public List<TicketOrder> getAllOrders() {
        try {
            return ticketOrderFacade.findAll();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
