package controller;

import entity.TransferNews;
import facade.TransferNewsFacade;
import controller.util.JsfUtil;
import controller.util.PaginationHelper;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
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
 * TransferNewsController - Manages transfer news
 */
@Named("transferNewsController")
@SessionScoped
public class TransferNewsController implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private TransferNews current;
    private DataModel items = null;
    @EJB
    private TransferNewsFacade ejbFacade;
    private PaginationHelper pagination;
    private int selectedItemIndex;

    public TransferNewsController() {
    }

    public TransferNews getSelected() {
        if (current == null) {
            current = new TransferNews();
            selectedItemIndex = -1;
        }
        return current;
    }

    private TransferNewsFacade getFacade() {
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
        current = (TransferNews) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "View";
    }

    public String prepareCreate() {
        current = new TransferNews();
        current.setTransferDate(new Date());
        current.setIsFeatured(false);
        selectedItemIndex = -1;
        return "Create";
    }

    public String create() {
        try {
            getFacade().create(current);
            JsfUtil.addSuccessMessage("Transfer news created successfully");
            return prepareCreate();
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error creating transfer news");
            return null;
        }
    }

    public String prepareEdit() {
        current = (TransferNews) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "Edit";
    }

    public String update() {
        try {
            getFacade().edit(current);
            JsfUtil.addSuccessMessage("Transfer news updated successfully");
            return "View";
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error updating transfer news");
            return null;
        }
    }

    public String destroy() {
        current = (TransferNews) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        performDestroy();
        recreatePagination();
        recreateModel();
        return "List";
    }

    private void performDestroy() {
        try {
            getFacade().remove(current);
            JsfUtil.addSuccessMessage("Transfer news deleted successfully");
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error deleting transfer news");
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

    public TransferNews getTransferNews(java.lang.Integer id) {
        return ejbFacade.find(id);
    }

    // ============================================
    // CUSTOM METHODS FOR BAHIR DAR KENEMA FC
    // ============================================

    private String selectedType = "ALL";
    private List<TransferNews> allTransfers;

    public String getSelectedType() {
        return selectedType;
    }

    public void setSelectedType(String selectedType) {
        this.selectedType = selectedType;
    }

    public List<TransferNews> getFilteredTransfers() {
        return getAllTransfers();
    }

    public List<TransferNews> getAllTransfers() {
        if (allTransfers == null) {
            try {
                if (ejbFacade != null) {
                    allTransfers = ejbFacade.findAll();
                } else {
                    allTransfers = new java.util.ArrayList<TransferNews>();
                }
            } catch (Exception e) {
                allTransfers = new java.util.ArrayList<TransferNews>();
            }
        }
        return allTransfers;
    }

    public List<TransferNews> getLatestTransfers() {
        return ejbFacade.findLatest(3);
    }

    public List<TransferNews> getFeaturedTransfers() {
        return ejbFacade.findFeatured();
    }

    public List<TransferNews> getSignings() {
        return ejbFacade.findByType("SIGNING");
    }

    public List<TransferNews> getDepartures() {
        return ejbFacade.findByType("DEPARTURE");
    }

    public List<TransferNews> getLoansIn() {
        return ejbFacade.findByType("LOAN_IN");
    }

    public List<TransferNews> getLoansOut() {
        return ejbFacade.findByType("LOAN_OUT");
    }

    public void createTransfer() {
        try {
            if (current.getTransferDate() == null) {
                current.setTransferDate(new Date());
            }
            if (current.getCreatedAt() == null) {
                current.setCreatedAt(new Date());
            }
            ejbFacade.create(current);
            allTransfers = null;
            current = new TransferNews();
            addSuccessMessage("Transfer news created successfully");
        } catch (Exception e) {
            addErrorMessage("Error creating transfer news: " + e.getMessage());
        }
    }

    public void updateTransfer() {
        try {
            ejbFacade.edit(current);
            allTransfers = null;
            addSuccessMessage("Transfer news updated successfully");
        } catch (Exception e) {
            addErrorMessage("Error updating transfer news: " + e.getMessage());
        }
    }

    public void deleteTransfer(TransferNews transfer) {
        try {
            ejbFacade.remove(transfer);
            allTransfers = null;
            addSuccessMessage("Transfer news deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting transfer news: " + e.getMessage());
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

    @FacesConverter(forClass = TransferNews.class)
    public static class TransferNewsConverter implements Converter {

        @Override
        public Object getAsObject(FacesContext facesContext, UIComponent component, String value) {
            if (value == null || value.length() == 0) {
                return null;
            }
            TransferNewsController controller = (TransferNewsController) facesContext.getApplication().getELResolver().
                    getValue(facesContext.getELContext(), null, "transferNewsController");
            return controller.getTransferNews(getKey(value));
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
            if (object instanceof TransferNews) {
                TransferNews o = (TransferNews) object;
                return getStringKey(o.getId());
            } else {
                throw new IllegalArgumentException("object " + object + " is of type " + object.getClass().getName() + "; expected type: " + TransferNews.class.getName());
            }
        }
    }
}
