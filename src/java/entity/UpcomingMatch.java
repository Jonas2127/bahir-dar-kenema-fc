package entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * UpcomingMatch Entity - Represents scheduled future matches
 * @author BahirDarKenemaFC
 */
@Entity
@Table(name = "upcoming_match")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "UpcomingMatch.findAll", query = "SELECT u FROM UpcomingMatch u ORDER BY u.matchDate ASC"),
    @NamedQuery(name = "UpcomingMatch.findById", query = "SELECT u FROM UpcomingMatch u WHERE u.id = :id"),
    @NamedQuery(name = "UpcomingMatch.findNext", query = "SELECT u FROM UpcomingMatch u WHERE u.matchDate > CURRENT_TIMESTAMP ORDER BY u.matchDate ASC"),
    @NamedQuery(name = "UpcomingMatch.findWithTickets", query = "SELECT u FROM UpcomingMatch u WHERE u.ticketAvailable = true AND u.matchDate > CURRENT_TIMESTAMP ORDER BY u.matchDate ASC")
})
public class UpcomingMatch implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "opponent")
    private String opponent;
    
    @Basic(optional = false)
    @NotNull
    @Column(name = "match_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date matchDate;
    
    @Size(max = 150)
    @Column(name = "venue")
    private String venue;
    
    @Size(max = 100)
    @Column(name = "competition")
    private String competition;
    
    @Column(name = "ticket_available")
    private Boolean ticketAvailable;
    
    @Size(max = 255)
    @Column(name = "opponent_logo")
    private String opponentLogo;
    
    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "match")
    private List<TicketCategory> ticketCategoryList;

    public UpcomingMatch() {
    }

    public UpcomingMatch(Integer id) {
        this.id = id;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOpponent() {
        return opponent;
    }

    public void setOpponent(String opponent) {
        this.opponent = opponent;
    }

    public Date getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(Date matchDate) {
        this.matchDate = matchDate;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getCompetition() {
        return competition;
    }

    public void setCompetition(String competition) {
        this.competition = competition;
    }

    public Boolean getTicketAvailable() {
        return ticketAvailable;
    }

    public void setTicketAvailable(Boolean ticketAvailable) {
        this.ticketAvailable = ticketAvailable;
    }

    public String getOpponentLogo() {
        return opponentLogo;
    }

    public void setOpponentLogo(String opponentLogo) {
        this.opponentLogo = opponentLogo;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @XmlTransient
    public List<TicketCategory> getTicketCategoryList() {
        return ticketCategoryList;
    }

    public void setTicketCategoryList(List<TicketCategory> ticketCategoryList) {
        this.ticketCategoryList = ticketCategoryList;
    }
    
    // Helper method to check if match is home game
    public boolean isHomeGame() {
        return venue != null && venue.contains("Bahir Dar");
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof UpcomingMatch)) {
            return false;
        }
        UpcomingMatch other = (UpcomingMatch) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "entity.UpcomingMatch[ id=" + id + " ]";
    }
}
