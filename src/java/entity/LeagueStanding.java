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
 * LeagueStanding Entity - Represents Ethiopian Premier League table
 * @author BahirDarKenemaFC
 */
@Entity
@Table(name = "league_standing")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "LeagueStanding.findAll", query = "SELECT l FROM LeagueStanding l ORDER BY l.points DESC, l.goalDifference DESC"),
    @NamedQuery(name = "LeagueStanding.findById", query = "SELECT l FROM LeagueStanding l WHERE l.id = :id"),
    @NamedQuery(name = "LeagueStanding.findByTeamName", query = "SELECT l FROM LeagueStanding l WHERE l.teamName = :teamName"),
    @NamedQuery(name = "LeagueStanding.findTop", query = "SELECT l FROM LeagueStanding l ORDER BY l.points DESC, l.goalDifference DESC")
})
public class LeagueStanding implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "team_name")
    private String teamName;
    
    @Column(name = "played")
    private Integer played;
    
    @Column(name = "won")
    private Integer won;
    
    @Column(name = "drawn")
    private Integer drawn;
    
    @Column(name = "lost")
    private Integer lost;
    
    @Column(name = "goals_for")
    private Integer goalsFor;
    
    @Column(name = "goals_against")
    private Integer goalsAgainst;
    
    @Column(name = "goal_difference")
    private Integer goalDifference;
    
    @Column(name = "points")
    private Integer points;
    
    @Size(max = 255)
    @Column(name = "logo_path")
    private String logoPath;
    
    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    public LeagueStanding() {
    }

    public LeagueStanding(Integer id) {
        this.id = id;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public Integer getPlayed() {
        return played;
    }

    public void setPlayed(Integer played) {
        this.played = played;
    }

    public Integer getWon() {
        return won;
    }

    public void setWon(Integer won) {
        this.won = won;
    }

    public Integer getDrawn() {
        return drawn;
    }

    public void setDrawn(Integer drawn) {
        this.drawn = drawn;
    }

    public Integer getLost() {
        return lost;
    }

    public void setLost(Integer lost) {
        this.lost = lost;
    }

    public Integer getGoalsFor() {
        return goalsFor;
    }

    public void setGoalsFor(Integer goalsFor) {
        this.goalsFor = goalsFor;
    }

    public Integer getGoalsAgainst() {
        return goalsAgainst;
    }

    public void setGoalsAgainst(Integer goalsAgainst) {
        this.goalsAgainst = goalsAgainst;
    }

    public Integer getGoalDifference() {
        return goalDifference;
    }

    public void setGoalDifference(Integer goalDifference) {
        this.goalDifference = goalDifference;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public String getLogoPath() {
        return logoPath;
    }

    public void setLogoPath(String logoPath) {
        this.logoPath = logoPath;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Helper method to check if this is our team
    public boolean isOurTeam() {
        return teamName != null && teamName.contains("Bahir Dar Kenema");
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof LeagueStanding)) {
            return false;
        }
        LeagueStanding other = (LeagueStanding) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "entity.LeagueStanding[ id=" + id + " ]";
    }
}
