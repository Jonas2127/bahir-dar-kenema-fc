package controller;

import entity.News;
import facade.NewsFacade;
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
 * NewsController - Manages news articles for Bahir Dar Kenema FC
 */
@Named("newsController")
@SessionScoped
public class NewsController implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private News current;
    private DataModel items = null;
    @EJB
    private NewsFacade ejbFacade;
    private PaginationHelper pagination;
    private int selectedItemIndex;

    public NewsController() {
    }

    public News getSelected() {
        if (current == null) {
            current = new News();
            selectedItemIndex = -1;
        }
        return current;
    }

    private NewsFacade getFacade() {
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
        current = (News) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "View";
    }

    public String prepareCreate() {
        current = new News();
        current.setPublishDate(new Date());
        current.setIsFeatured(false);
        selectedItemIndex = -1;
        return "Create";
    }

    public String create() {
        try {
            getFacade().create(current);
            JsfUtil.addSuccessMessage("News article created successfully");
            return prepareCreate();
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error creating news article");
            return null;
        }
    }

    public String prepareEdit() {
        current = (News) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "Edit";
    }

    public String update() {
        try {
            getFacade().edit(current);
            JsfUtil.addSuccessMessage("News article updated successfully");
            return "View";
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error updating news article");
            return null;
        }
    }

    public String destroy() {
        current = (News) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        performDestroy();
        recreatePagination();
        recreateModel();
        return "List";
    }

    private void performDestroy() {
        try {
            getFacade().remove(current);
            JsfUtil.addSuccessMessage("News article deleted successfully");
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, "Error deleting news article");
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

    public News getNews(java.lang.Integer id) {
        return ejbFacade.find(id);
    }

    // ============================================
    // CUSTOM METHODS FOR BAHIR DAR KENEMA FC
    // ============================================

    private List<News> recentNews;
    private List<News> newsList;
    private Integer newsId;
    private int currentPage = 0;
    private int pageSize = 10;
    private int totalPages;

    public List<News> getRecentNews() {
        if (recentNews == null) {
            recentNews = ejbFacade.findRecent(6);
        }
        return recentNews;
    }

    /**
     * Get all news articles (fresh from database each time)
     */
    public List<News> getAllNews() {
        return ejbFacade.findAll();
    }

    public List<News> getLatestNews() {
        return ejbFacade.findLatest(3);
    }

    public List<News> getFeaturedNews() {
        return ejbFacade.findFeatured();
    }

    public List<News> getNewsList() {
        if (newsList == null) {
            newsList = ejbFacade.findPaginated(currentPage, pageSize);
            int totalCount = ejbFacade.count();
            totalPages = (int) Math.ceil((double) totalCount / pageSize);
        }
        return newsList;
    }

    public void loadNewsDetail() {
        if (newsId != null) {
            current = ejbFacade.find(newsId);
        }
    }

    public String viewNews(News news) {
        return "news-detail?faces-redirect=true&id=" + news.getId();
    }

    public void nextPage() {
        if (currentPage < totalPages - 1) {
            currentPage++;
            newsList = null;
        }
    }

    public void previousPage() {
        if (currentPage > 0) {
            currentPage--;
            newsList = null;
        }
    }

    public boolean isHasPreviousPage() {
        return currentPage > 0;
    }

    public boolean isHasNextPage() {
        return currentPage < totalPages - 1;
    }

    public Integer getNewsId() {
        return newsId;
    }

    public void setNewsId(Integer newsId) {
        this.newsId = newsId;
    }

    /**
     * Get the selected news article (alias for current)
     */
    public News getSelectedNews() {
        return current;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void createNews() {
        try {
            if (current.getPublishDate() == null) {
                current.setPublishDate(new Date());
            }
            ejbFacade.create(current);
            recentNews = null;
            newsList = null;
            current = new News();
            addSuccessMessage("News article created successfully");
        } catch (Exception e) {
            addErrorMessage("Error creating news: " + e.getMessage());
        }
    }

    public void updateNews() {
        try {
            ejbFacade.edit(current);
            recentNews = null;
            newsList = null;
            addSuccessMessage("News article updated successfully");
        } catch (Exception e) {
            addErrorMessage("Error updating news: " + e.getMessage());
        }
    }

    public void deleteNews(News news) {
        try {
            ejbFacade.remove(news);
            recentNews = null;
            newsList = null;
            addSuccessMessage("News article deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting news: " + e.getMessage());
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

    @FacesConverter(forClass = News.class)
    public static class NewsControllerConverter implements Converter {

        @Override
        public Object getAsObject(FacesContext facesContext, UIComponent component, String value) {
            if (value == null || value.length() == 0) {
                return null;
            }
            NewsController controller = (NewsController) facesContext.getApplication().getELResolver().
                    getValue(facesContext.getELContext(), null, "newsController");
            return controller.getNews(getKey(value));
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
            if (object instanceof News) {
                News o = (News) object;
                return getStringKey(o.getId());
            } else {
                throw new IllegalArgumentException("object " + object + " is of type " + object.getClass().getName() + "; expected type: " + News.class.getName());
            }
        }
    }
}
