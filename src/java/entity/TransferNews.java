package entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * TransferNews Entity - Represents player transfer information
 * @author BahirDarKenemaFC
 */
@Entity
@Table(name = "transfer_news")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TransferNews.findAll", query = "SELECT t FROM TransferNews t ORDER BY t.transferDate DESC"),
    @NamedQuery(name = "TransferNews.findById", query = "SELECT t FROM TransferNews t WHERE t.id = :id"),
    @NamedQuery(name = "TransferNews.findFeatured", query = "SELECT t FROM TransferNews t WHERE t.isFeatured = true ORDER BY t.transferDate DESC"),
    @NamedQuery(name = "TransferNews.findByType", query = "SELECT t FROM TransferNews t WHERE t.transferType = :transferType ORDER BY t.transferDate DESC")
})
public class TransferNews implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "player_name")
    private String playerName;
    
    @Size(max = 10)
    @Column(name = "position")
    private String position;
    
    @Size(max = 100)
    @Column(name = "previous_club")
    private String previousClub;
    
    @Size(max = 100)
    @Column(name = "new_club")
    private String newClub;
    
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 20)
    @Column(name = "transfer_type")
    private String transferType;
    
    @Size(max = 50)
    @Column(name = "transfer_fee")
    private String transferFee;
    
    @Column(name = "transfer_date")
    @Temporal(TemporalType.DATE)
    private Date transferDate;
    
    @Lob
    @Size(max = 65535)
    @Column(name = "description")
    private String description;
    
    @Size(max = 255)
    @Column(name = "image_path")
    private String imagePath;
    
    @Column(name = "is_featured")
    private Boolean isFeatured;
    
    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    public TransferNews() {
    }

    public TransferNews(Integer id) {
        this.id = id;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getPreviousClub() {
        return previousClub;
    }

    public void setPreviousClub(String previousClub) {
        this.previousClub = previousClub;
    }

    public String getNewClub() {
        return newClub;
    }

    public void setNewClub(String newClub) {
        this.newClub = newClub;
    }

    public String getTransferType() {
        return transferType;
    }

    public void setTransferType(String transferType) {
        this.transferType = transferType;
    }

    public String getTransferFee() {
        return transferFee;
    }

    public void setTransferFee(String transferFee) {
        this.transferFee = transferFee;
    }

    public Date getTransferDate() {
        return transferDate;
    }

    public void setTransferDate(Date transferDate) {
        this.transferDate = transferDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    // Helper method to get transfer type display name
    public String getTransferTypeDisplay() {
        if (transferType == null) return "";
        switch (transferType) {
            case "SIGNING": return "New Signing";
            case "DEPARTURE": return "Departure";
            case "LOAN_IN": return "Loan In";
            case "LOAN_OUT": return "Loan Out";
            default: return transferType;
        }
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof TransferNews)) {
            return false;
        }
        TransferNews other = (TransferNews) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "entity.TransferNews[ id=" + id + " ]";
    }
}
