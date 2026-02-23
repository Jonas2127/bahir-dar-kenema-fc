package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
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
 * TicketCategory Entity - Represents ticket types for matches
 * @author BahirDarKenemaFC
 */
@Entity
@Table(name = "ticket_category")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TicketCategory.findAll", query = "SELECT t FROM TicketCategory t"),
    @NamedQuery(name = "TicketCategory.findById", query = "SELECT t FROM TicketCategory t WHERE t.id = :id"),
    @NamedQuery(name = "TicketCategory.findByMatch", query = "SELECT t FROM TicketCategory t WHERE t.match.id = :matchId"),
    @NamedQuery(name = "TicketCategory.findAvailable", query = "SELECT t FROM TicketCategory t WHERE t.match.id = :matchId AND t.availableSeats > 0")
})
public class TicketCategory implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "category_name")
    private String categoryName;
    
    @Basic(optional = false)
    @NotNull
    @Column(name = "price")
    private BigDecimal price;
    
    @Basic(optional = false)
    @NotNull
    @Column(name = "total_seats")
    private int totalSeats;
    
    @Basic(optional = false)
    @NotNull
    @Column(name = "available_seats")
    private int availableSeats;
    
    @Size(max = 255)
    @Column(name = "description")
    private String description;
    
    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    
    @JoinColumn(name = "match_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    private UpcomingMatch match;
    
    @OneToMany(mappedBy = "category")
    private List<TicketOrder> ticketOrderList;

    public TicketCategory() {
    }

    public TicketCategory(Integer id) {
        this.id = id;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public UpcomingMatch getMatch() {
        return match;
    }

    public void setMatch(UpcomingMatch match) {
        this.match = match;
    }

    @XmlTransient
    public List<TicketOrder> getTicketOrderList() {
        return ticketOrderList;
    }

    public void setTicketOrderList(List<TicketOrder> ticketOrderList) {
        this.ticketOrderList = ticketOrderList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof TicketCategory)) {
            return false;
        }
        TicketCategory other = (TicketCategory) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "entity.TicketCategory[ id=" + id + " ]";
    }
}
