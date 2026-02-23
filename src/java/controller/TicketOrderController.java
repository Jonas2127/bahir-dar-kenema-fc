package controller;

import entity.TicketCategory;
import entity.TicketOrder;
import entity.UpcomingMatch;
import entity.SiteUser;
import facade.TicketCategoryFacade;
import facade.TicketOrderFacade;
import facade.UpcomingMatchFacade;
import controller.util.JsfUtil;
import controller.util.PaginationHelper;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import javax.ejb.EJB;
import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import javax.faces.model.DataModel;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.faces.application.FacesMessage;

/**
 * TicketOrderController - Manages ticket orders
 */
@Named("ticketOrderController")
@SessionScoped
public class TicketOrderController implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private TicketOrder current;
    private DataModel items = null;
    @EJB
    private TicketOrderFacade ejbFacade;
    @EJB
    private TicketCategoryFacade ticketCategoryFacade;
    @EJB
    private UpcomingMatchFacade upcomingMatchFacade;
    private PaginationHelper pagination;
    private int selectedItemIndex;

    public TicketOrderController() {
    }

    public TicketOrder getSelected() {
        if (current == null) {
            current = new TicketOrder();
            selectedItemIndex = -1;
        }
        return current;
    }

    private TicketOrderFacade getFacade() {
        return ejbFacade;
    }

    public PaginationHelper getPagination() {
        if (pagination == null) {
            pagination = new PaginationHelper(10) {
                @Override
                public int getItemsCount() {
                    return getFacade().count();
                }

                @Override
                public DataModel createPageDataModel() {
                    return new ListDataModel(getFacade().findRange(new int[]{getPageFirstItem(), getPageFirstItem() + getPageSize()}));
                }
            };
        }
        return pagination;
    }

    public String prepareList() {
        recreateModel();
        return "List";
    }

    public String prepareView() {
        current = (TicketOrder) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "View";
    }

    public String prepareCreate() {
        current = new TicketOrder();
        selectedItemIndex = -1;
        return "Create";
    }

    public String create() {
        try {
            getFacade().create(current);
            JsfUtil.addSuccessMessage("Ticket order created successfully");
            return prepareCreate();
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error creating ticket order");
            return null;
        }
    }

    public String prepareEdit() {
        current = (TicketOrder) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "Edit";
    }

    public String update() {
        try {
            getFacade().edit(current);
            JsfUtil.addSuccessMessage("Ticket order updated successfully");
            return "View";
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error updating ticket order");
            return null;
        }
    }

    public String destroy() {
        current = (TicketOrder) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        performDestroy();
        recreatePagination();
        recreateModel();
        return "List";
    }

    private void performDestroy() {
        try {
            getFacade().remove(current);
            JsfUtil.addSuccessMessage("Ticket order deleted successfully");
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error deleting ticket order");
        }
    }

    public DataModel getItems() {
        if (items == null) {
            items = getPagination().createPageDataModel();
        }
        return items;
    }

    private void recreateModel() {
        items = null;
    }

    private void recreatePagination() {
        pagination = null;
    }

    public String next() {
        getPagination().nextPage();
        recreateModel();
        return "List";
    }

    public String previous() {
        getPagination().previousPage();
        recreateModel();
        return "List";
    }

    public SelectItem[] getItemsAvailableSelectMany() {
        return JsfUtil.getSelectItems(ejbFacade.findAll(), false);
    }

    public SelectItem[] getItemsAvailableSelectOne() {
        return JsfUtil.getSelectItems(ejbFacade.findAll(), true);
    }

    public TicketOrder getTicketOrder(java.lang.Integer id) {
        return ejbFacade.find(id);
    }

    // ============================================
    // CUSTOM METHODS FOR BAHIR DAR KENEMA FC
    // ============================================

    private Integer selectedMatchId;
    private Integer selectedCategoryId;
    private int quantity = 1;
    private String lastBookingReference;

    public String purchaseTickets(SiteUser user) {
        if (selectedCategoryId == null) {
            addErrorMessage("Please select a ticket category");
            return null;
        }
        if (quantity < 1 || quantity > 10) {
            addErrorMessage("Quantity must be between 1 and 10");
            return null;
        }
        if (user == null) {
            addErrorMessage("Please login to purchase tickets");
            return null;
        }

        TicketCategory category = ticketCategoryFacade.find(selectedCategoryId);
        if (category == null) {
            addErrorMessage("Invalid ticket category");
            return null;
        }
        if (category.getAvailableSeats() < quantity) {
            addErrorMessage("Not enough seats available. Only " + category.getAvailableSeats() + " seats left.");
            return null;
        }

        TicketOrder order = new TicketOrder();
        order.setUser(user);
        order.setMatch(category.getMatch());
        order.setCategory(category);
        order.setQuantity(quantity);
        order.setTotalPrice(category.getPrice().multiply(new BigDecimal(quantity)));
        order.setBookingReference(ejbFacade.generateBookingReference());
        order.setOrderDate(new Date());
        order.setStatus("CONFIRMED");
        order.setCreatedAt(new Date());

        ejbFacade.create(order);
        ticketCategoryFacade.decreaseAvailableSeats(selectedCategoryId, quantity);

        lastBookingReference = order.getBookingReference();
        addSuccessMessage("Tickets purchased successfully! Your booking reference is: " + lastBookingReference);
        clearOrderFields();
        return null;
    }

    public List<TicketOrder> getAllOrders() {
        return ejbFacade.findAll();
    }

    public List<TicketOrder> getOrdersByUser(Integer userId) {
        return ejbFacade.findByUser(userId);
    }

    public TicketOrder findByBookingReference(String reference) {
        return ejbFacade.findByBookingReference(reference);
    }

    public List<UpcomingMatch> getMatchesWithTickets() {
        return upcomingMatchFacade.findWithTicketsAvailable();
    }

    public List<TicketCategory> getCategoriesForMatch() {
        if (selectedMatchId != null) {
            return ticketCategoryFacade.findAvailableByMatch(selectedMatchId);
        }
        return null;
    }

    private void clearOrderFields() {
        selectedMatchId = null;
        selectedCategoryId = null;
        quantity = 1;
    }

    private void addSuccessMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", message));
    }

    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }

    // Getters and Setters
    public Integer getSelectedMatchId() {
        return selectedMatchId;
    }

    public void setSelectedMatchId(Integer selectedMatchId) {
        this.selectedMatchId = selectedMatchId;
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

    @FacesConverter(forClass = TicketOrder.class)
    public static class TicketOrderConverter implements Converter {

        @Override
        public Object getAsObject(FacesContext facesContext, UIComponent component, String value) {
            if (value == null || value.length() == 0) {
                return null;
            }
            TicketOrderController controller = (TicketOrderController) facesContext.getApplication().getELResolver().
                    getValue(facesContext.getELContext(), null, "ticketOrderController");
            return controller.getTicketOrder(getKey(value));
        }

        java.lang.Integer getKey(String value) {
            java.lang.Integer key;
            key = Integer.valueOf(value);
            return key;
        }

        String getStringKey(java.lang.Integer value) {
            StringBuilder sb = new StringBuilder();
            sb.append(value);
            return sb.toString();
        }

        @Override
        public String getAsString(FacesContext facesContext, UIComponent component, Object object) {
            if (object == null) {
                return null;
            }
            if (object instanceof TicketOrder) {
                TicketOrder o = (TicketOrder) object;
                return getStringKey(o.getId());
            } else {
                throw new IllegalArgumentException("object " + object + " is of type " + object.getClass().getName() + "; expected type: " + TicketOrder.class.getName());
            }
        }
    }
}
