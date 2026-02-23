package controller;

import entity.LeagueStanding;
import entity.MatchResult;
import entity.News;
import entity.TransferNews;
import entity.UpcomingMatch;
import facade.LeagueStandingFacade;
import facade.MatchResultFacade;
import facade.NewsFacade;
import facade.TransferNewsFacade;
import facade.UpcomingMatchFacade;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

/**
 * HomeController - Manages homepage data display
 * Provides data for next match countdown, latest news, recent results,
 * league standings, and transfer news.
 * 
 * @author BahirDarKenemaFC
 */
@ManagedBean(name = "homeController")
@ViewScoped
public class HomeController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private UpcomingMatchFacade upcomingMatchFacade;
    
    @EJB
    private NewsFacade newsFacade;
    
    @EJB
    private MatchResultFacade matchResultFacade;
    
    @EJB
    private LeagueStandingFacade leagueStandingFacade;
    
    @EJB
    private TransferNewsFacade transferNewsFacade;

    // Data properties
    private UpcomingMatch nextMatch;
    private List<News> latestNews;
    private List<MatchResult> recentResults;
    private List<LeagueStanding> topStandings;
    private List<TransferNews> latestTransfers;

    /**
     * Default constructor
     */
    public HomeController() {
        latestNews = new ArrayList<>();
        recentResults = new ArrayList<>();
        topStandings = new ArrayList<>();
        latestTransfers = new ArrayList<>();
    }

    /**
     * Initialize homepage data on bean creation
     */
    @PostConstruct
    public void init() {
        loadNextMatch();
        loadLatestNews();
        loadRecentResults();
        loadTopStandings();
        loadLatestTransfers();
    }

    /**
     * Load the next upcoming match
     */
    private void loadNextMatch() {
        try {
            if (upcomingMatchFacade != null) {
                // First try to get any match (for testing)
                List<UpcomingMatch> allMatches = upcomingMatchFacade.findAll();
                if (allMatches != null && !allMatches.isEmpty()) {
                    // Find first future match
                    Date now = new Date();
                    for (UpcomingMatch match : allMatches) {
                        if (match.getMatchDate() != null && match.getMatchDate().after(now)) {
                            nextMatch = match;
                            break;
                        }
                    }
                    // If no future match, just use the first one
                    if (nextMatch == null) {
                        nextMatch = allMatches.get(0);
                    }
                }
            }
        } catch (Exception e) {
            nextMatch = null;
        }
    }

    /**
     * Load latest news articles (3 items)
     */
    private void loadLatestNews() {
        try {
            if (newsFacade != null) {
                latestNews = newsFacade.findLatest(3);
                if (latestNews == null) {
                    latestNews = new ArrayList<>();
                }
            }
        } catch (Exception e) {
            latestNews = new ArrayList<>();
        }
    }

    /**
     * Load recent match results (5 items)
     */
    private void loadRecentResults() {
        try {
            if (matchResultFacade != null) {
                recentResults = matchResultFacade.findRecent(5);
                if (recentResults == null) {
                    recentResults = new ArrayList<>();
                }
            }
        } catch (Exception e) {
            recentResults = new ArrayList<>();
        }
    }

    /**
     * Load top 5 teams in league standings
     */
    private void loadTopStandings() {
        try {
            if (leagueStandingFacade != null) {
                topStandings = leagueStandingFacade.findTop(5);
                if (topStandings == null) {
                    topStandings = new ArrayList<>();
                }
            }
        } catch (Exception e) {
            topStandings = new ArrayList<>();
        }
    }

    /**
     * Load latest transfer news (3 items)
     */
    private void loadLatestTransfers() {
        try {
            if (transferNewsFacade != null) {
                latestTransfers = transferNewsFacade.findLatest(3);
                if (latestTransfers == null) {
                    latestTransfers = new ArrayList<>();
                }
            }
        } catch (Exception e) {
            latestTransfers = new ArrayList<>();
        }
    }

    // ============================================
    // COUNTDOWN CALCULATION METHODS
    // ============================================

    /**
     * Calculate days until next match
     * @return Number of days, or 0 if no match scheduled
     */
    public long getDaysUntilMatch() {
        if (nextMatch == null || nextMatch.getMatchDate() == null) {
            return 0;
        }
        long diff = nextMatch.getMatchDate().getTime() - new Date().getTime();
        if (diff < 0) return 0;
        return diff / (1000 * 60 * 60 * 24);
    }

    /**
     * Calculate hours until next match (remainder after days)
     * @return Number of hours (0-23), or 0 if no match scheduled
     */
    public long getHoursUntilMatch() {
        if (nextMatch == null || nextMatch.getMatchDate() == null) {
            return 0;
        }
        long diff = nextMatch.getMatchDate().getTime() - new Date().getTime();
        if (diff < 0) return 0;
        return (diff / (1000 * 60 * 60)) % 24;
    }

    /**
     * Calculate minutes until next match (remainder after hours)
     * @return Number of minutes (0-59), or 0 if no match scheduled
     */
    public long getMinutesUntilMatch() {
        if (nextMatch == null || nextMatch.getMatchDate() == null) {
            return 0;
        }
        long diff = nextMatch.getMatchDate().getTime() - new Date().getTime();
        if (diff < 0) return 0;
        return (diff / (1000 * 60)) % 60;
    }

    // ============================================
    // GETTERS
    // ============================================

    /**
     * Get the next upcoming match
     * @return UpcomingMatch or null if none scheduled
     */
    public UpcomingMatch getNextMatch() {
        return nextMatch;
    }

    /**
     * Get latest news articles
     * @return List of News (up to 3 items)
     */
    public List<News> getLatestNews() {
        return latestNews;
    }

    /**
     * Get recent match results
     * @return List of MatchResult (up to 5 items)
     */
    public List<MatchResult> getRecentResults() {
        return recentResults;
    }

    /**
     * Get top league standings
     * @return List of LeagueStanding (up to 5 teams)
     */
    public List<LeagueStanding> getTopStandings() {
        return topStandings;
    }

    /**
     * Get latest transfer news
     * @return List of TransferNews (up to 3 items)
     */
    public List<TransferNews> getLatestTransfers() {
        return latestTransfers;
    }
}
