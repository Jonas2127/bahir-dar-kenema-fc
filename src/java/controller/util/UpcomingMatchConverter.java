package controller.util;

import entity.UpcomingMatch;
import entity.UpcomingMatch;
import facade.UpcomingMatchFacade;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import javax.naming.InitialContext;
import javax.naming.NamingException;

/**
 * Converter for UpcomingMatch entity in JSF dropdowns
 * Compatible with JSF 2.2 / JDK 1.8
 */
@FacesConverter("upcomingMatchConverter")
public class UpcomingMatchConverter implements Converter {

    private UpcomingMatchFacade getUpcomingMatchFacade() {
        try {
            InitialContext ic = new InitialContext();
            return (UpcomingMatchFacade) ic.lookup("java:module/UpcomingMatchFacade");
        } catch (NamingException e) {
            try {
                InitialContext ic = new InitialContext();
                return (UpcomingMatchFacade) ic.lookup("java:global/BahirDarKenemaFC/UpcomingMatchFacade");
            } catch (NamingException ex) {
                return null;
            }
        }
    }

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            Integer id = Integer.valueOf(value);
            UpcomingMatchFacade facade = getUpcomingMatchFacade();
            if (facade != null) {
                return facade.find(id);
            }
            return null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof UpcomingMatch) {
            UpcomingMatch match = (UpcomingMatch) value;
            if (match.getId() != null) {
                return match.getId().toString();
            }
        }
        return "";
    }
}
