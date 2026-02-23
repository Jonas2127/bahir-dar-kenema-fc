package controller;

import entity.MatchResult;
import facade.MatchResultFacade;
import controller.util.JsfUtil;
import controller.util.PaginationHelper;

import java.io.Serializable;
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
 * MatchResultController - Manages match results for Bahir Dar Kenema FC
 */
@Named("matchResultController")
@SessionScoped
public class MatchResultController implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private MatchResult current;
    private DataModel items = null;
    @EJB
    private MatchResultFacade ejbFacade;
    private PaginationHelper pagination;
    private int selectedItemIndex;

    public MatchResultController() {
    }

    public MatchResult getSelected() {
        if (current == null) {
            current = new MatchResult();
            selectedItemIndex = -1;
        }
        return current;
    }

    private MatchResultFacade getFacade() {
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
        current = (MatchResult) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "View";
    }

    public String prepareCreate() {
        current = new MatchResult();
        selectedItemIndex = -1;
        return "Create";
    }

    public String create() {
        try {
            getFacade().create(current);
            JsfUtil.addSuccessMessage("Match result created successfully");
            return prepareCreate();
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error creating match result");
            return null;
        }
    }

    public String prepareEdit() {
        current = (MatchResult) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "Edit";
    }

    public String update() {
        try {
            getFacade().edit(current);
            JsfUtil.addSuccessMessage("Match result updated successfully");
            return "View";
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error updating match result");
            return null;
        }
    }

    public String destroy() {
        current = (MatchResult) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        performDestroy();
        recreatePagination();
        recreateModel();
        return "List";
    }

    private void performDestroy() {
        try {
            getFacade().remove(current);
            JsfUtil.addSuccessMessage("Match result deleted successfully");
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error deleting match result");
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

    public MatchResult getMatchResult(java.lang.Integer id) {
        return ejbFacade.find(id);
    }

    // ============================================
    // CUSTOM METHODS FOR BAHIR DAR KENEMA FC
    // ============================================

    private List<MatchResult> recentResults;

    public List<MatchResult> getRecentResults() {
        if (recentResults == null) {
            recentResults = ejbFacade.findRecent(5);
        }
        return recentResults;
    }

    public List<MatchResult> getAllResults() {
        return ejbFacade.findAll();
    }

    public int[] getStatistics() {
        return ejbFacade.getStatistics();
    }

    public int getWins() {
        return ejbFacade.getStatistics()[0];
    }

    public int getDraws() {
        return ejbFacade.getStatistics()[1];
    }

    public int getLosses() {
        return ejbFacade.getStatistics()[2];
    }

    public List<MatchResult> getResultsByCompetition(String competition) {
        return ejbFacade.findByCompetition(competition);
    }

    public void createResult() {
        try {
            ejbFacade.create(current);
            recentResults = null;
            current = new MatchResult();
            addSuccessMessage("Match result created successfully");
        } catch (Exception e) {
            addErrorMessage("Error creating match result: " + e.getMessage());
        }
    }

    public void updateResult() {
        try {
            ejbFacade.edit(current);
            recentResults = null;
            addSuccessMessage("Match result updated successfully");
        } catch (Exception e) {
            addErrorMessage("Error updating match result: " + e.getMessage());
        }
    }

    public void deleteResult(MatchResult result) {
        try {
            ejbFacade.remove(result);
            recentResults = null;
            addSuccessMessage("Match result deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting match result: " + e.getMessage());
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

    @FacesConverter(forClass = MatchResult.class)
    public static class MatchResultControllerConverter implements Converter {

        @Override
        public Object getAsObject(FacesContext facesContext, UIComponent component, String value) {
            if (value == null || value.length() == 0) {
                return null;
            }
            MatchResultController controller = (MatchResultController) facesContext.getApplication().getELResolver().
                    getValue(facesContext.getELContext(), null, "matchResultController");
            return controller.getMatchResult(getKey(value));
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
            if (object instanceof MatchResult) {
                MatchResult o = (MatchResult) object;
                return getStringKey(o.getId());
            } else {
                throw new IllegalArgumentException("object " + object + " is of type " + object.getClass().getName() + "; expected type: " + MatchResult.class.getName());
            }
        }
    }
}
