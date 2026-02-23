package entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * MatchResult Entity - Represents completed match results
 * @author BahirDarKenemaFC
 */
@Entity
@Table(name = "match_result")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "MatchResult.findAll", query = "SELECT m FROM MatchResult m ORDER BY m.matchDate DESC"),
    @NamedQuery(name = "MatchResult.findById", query = "SELECT m FROM MatchResult m WHERE m.id = :id"),
    @NamedQuery(name = "MatchResult.findRecent", query = "SELECT m FROM MatchResult m ORDER BY m.matchDate DESC"),
    @NamedQuery(name = "MatchResult.findByCompetition", query = "SELECT m FROM MatchResult m WHERE m.competition = :competition ORDER BY m.matchDate DESC")
})
public class MatchResult implements Serializable {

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
    @Temporal(TemporalType.DATE)
    private Date matchDate;
    
    @Basic(optional = false)
    @NotNull
    @Column(name = "home_score")
    private int homeScore;
    
    @Basic(optional = false)
    @NotNull
    @Column(name = "away_score")
    private int awayScore;
    
    @Size(max = 150)
    @Column(name = "venue")
    private String venue;
    
    @Size(max = 100)
    @Column(name = "competition")
    private String competition;
    
    @Column(name = "is_home_game")
    private Boolean isHomeGame;
    
    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    public MatchResult() {
    }

    public MatchResult(Integer id) {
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

    public int getHomeScore() {
        return homeScore;
    }

    public void setHomeScore(int homeScore) {
        this.homeScore = homeScore;
    }

    public int getAwayScore() {
        return awayScore;
    }

    public void setAwayScore(int awayScore) {
        this.awayScore = awayScore;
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

    public Boolean getIsHomeGame() {
        return isHomeGame;
    }

    public void setIsHomeGame(Boolean isHomeGame) {
        this.isHomeGame = isHomeGame;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    // Helper method to get score display (e.g., "2 - 1" or "1 - 2")
    public String getScoreDisplay() {
        if (isHomeGame != null && isHomeGame) {
            return homeScore + " - " + awayScore;
        } else {
            return awayScore + " - " + homeScore;
        }
    }
    
    // Helper method to get result (W/D/L)
    public String getResult() {
        int ourScore = (isHomeGame != null && isHomeGame) ? homeScore : awayScore;
        int theirScore = (isHomeGame != null && isHomeGame) ? awayScore : homeScore;
        
        if (ourScore > theirScore) return "W";
        if (ourScore < theirScore) return "L";
        return "D";
    }
    
    // Helper method to get result CSS class
    public String getResultClass() {
        String result = getResult();
        switch (result) {
            case "W": return "result-win";
            case "L": return "result-loss";
            default: return "result-draw";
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
        if (!(object instanceof MatchResult)) {
            return false;
        }
        MatchResult other = (MatchResult) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "entity.MatchResult[ id=" + id + " ]";
    }
}
