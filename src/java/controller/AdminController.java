package controller;

import entity.AdminUser;
import entity.Player;
import entity.News;
import entity.MatchResult;
import entity.UpcomingMatch;
import entity.LeagueStanding;
import entity.TransferNews;
import entity.ClubAchievement;
import entity.TicketCategory;
import entity.ContactMessage;
import facade.PlayerFacade;
import facade.NewsFacade;
import facade.MatchResultFacade;
import facade.UpcomingMatchFacade;
import facade.LeagueStandingFacade;
import facade.TransferNewsFacade;
import facade.ClubAchievementFacade;
import facade.TicketCategoryFacade;
import facade.ContactMessageFacade;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Named;
import javax.inject.Inject;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

@Named("adminController")
@SessionScoped
public class AdminController implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private PlayerFacade playerFacade;
    @EJB
    private NewsFacade newsFacade;
    @EJB
    private MatchResultFacade matchResultFacade;
    @EJB
    private UpcomingMatchFacade upcomingMatchFacade;
    @EJB
    private LeagueStandingFacade leagueStandingFacade;
    @EJB
    private TransferNewsFacade transferNewsFacade;
    @EJB
    private ClubAchievementFacade achievementFacade;
    @EJB
    private TicketCategoryFacade ticketCategoryFacade;
    @EJB
    private ContactMessageFacade contactMessageFacade;

    @Inject
    private AdminUserController adminUserController;

    private Player selectedPlayer;
    private News selectedNews;
    private MatchResult selectedMatchResult;
    private UpcomingMatch selectedUpcomingMatch;
    private LeagueStanding selectedStanding;
    private TransferNews selectedTransfer;
    private ClubAchievement selectedAchievement;
    private TicketCategory selectedTicketCategory;

    @PostConstruct
    public void init() {
        selectedPlayer = new Player();
    }

    public void checkAdminAccess() {
        if (!adminUserController.isAdminLoggedIn()) {
            try {
                FacesContext.getCurrentInstance().getExternalContext()
                    .redirect(FacesContext.getCurrentInstance().getExternalContext()
                        .getRequestContextPath() + "/login.xhtml");
            } catch (Exception e) {
            }
        }
    }

    public List<Player> getPlayers() {
        try {
            return playerFacade.findAll();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void prepareNewPlayer() {
        selectedPlayer = new Player();
        selectedPlayer.setIsActive(true);
    }

    public void setSelectedPlayer(Player player) {
        this.selectedPlayer = player;
    }

    public Player getSelectedPlayer() {
        if (selectedPlayer == null) {
            selectedPlayer = new Player();
        }
        return selectedPlayer;
    }

    public void savePlayer() {
        try {
            // Set created_at for new players
            if (selectedPlayer.getId() == null) {
                selectedPlayer.setCreatedAt(new Date());
                playerFacade.create(selectedPlayer);
                addSuccessMessage("Player created successfully");
            } else {
                playerFacade.edit(selectedPlayer);
                addSuccessMessage("Player updated successfully");
            }
            selectedPlayer = new Player();
        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessage("Error saving player: " + e.getMessage());
        }
    }

    public void deletePlayer(Player player) {
        try {
            playerFacade.remove(player);
            addSuccessMessage("Player deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting player: " + e.getMessage());
        }
    }

    public List<News> getNewsList() {
        try {
            return newsFacade.findAll();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void prepareNewNews() {
        selectedNews = new News();
        selectedNews.setPublishDate(new Date());
        selectedNews.setIsFeatured(false);
    }

    public void setSelectedNews(News news) {
        this.selectedNews = news;
    }

    public News getSelectedNews() {
        if (selectedNews == null) {
            selectedNews = new News();
        }
        return selectedNews;
    }

    public void saveNews() {
        try {
            if (selectedNews.getId() == null) {
                // Set createdAt for new news
                selectedNews.setCreatedAt(new Date());
                // Set default publish date if not set
                if (selectedNews.getPublishDate() == null) {
                    selectedNews.setPublishDate(new Date());
                }
                // Set default isFeatured if null
                if (selectedNews.getIsFeatured() == null) {
                    selectedNews.setIsFeatured(false);
                }
                newsFacade.create(selectedNews);
                addSuccessMessage("News article created successfully");
            } else {
                newsFacade.edit(selectedNews);
                addSuccessMessage("News article updated successfully");
            }
            selectedNews = new News();
        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessage("Error saving news: " + e.getMessage());
        }
    }

    public void deleteNews(News news) {
        try {
            newsFacade.remove(news);
            addSuccessMessage("News article deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting news: " + e.getMessage());
        }
    }

    public List<MatchResult> getMatchResults() {
        try {
            return matchResultFacade.findAll();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void prepareNewMatchResult() {
        selectedMatchResult = new MatchResult();
        selectedMatchResult.setMatchDate(new Date());
    }

    public void setSelectedMatchResult(MatchResult match) {
        this.selectedMatchResult = match;
    }

    public MatchResult getSelectedMatchResult() {
        if (selectedMatchResult == null) {
            selectedMatchResult = new MatchResult();
        }
        return selectedMatchResult;
    }

    public void saveMatchResult() {
        try {
            if (selectedMatchResult.getId() == null) {
                matchResultFacade.create(selectedMatchResult);
                addSuccessMessage("Match result created successfully");
            } else {
                matchResultFacade.edit(selectedMatchResult);
                addSuccessMessage("Match result updated successfully");
            }
            selectedMatchResult = new MatchResult();
        } catch (Exception e) {
            addErrorMessage("Error saving match result: " + e.getMessage());
        }
    }

    public void deleteMatchResult(MatchResult match) {
        try {
            matchResultFacade.remove(match);
            addSuccessMessage("Match result deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting match result: " + e.getMessage());
        }
    }

    public List<UpcomingMatch> getUpcomingMatches() {
        try {
            return upcomingMatchFacade.findAll();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void prepareNewUpcomingMatch() {
        selectedUpcomingMatch = new UpcomingMatch();
        selectedUpcomingMatch.setMatchDate(new Date());
        selectedUpcomingMatch.setTicketAvailable(true);
    }

    public void setSelectedUpcomingMatch(UpcomingMatch match) {
        this.selectedUpcomingMatch = match;
    }

    public UpcomingMatch getSelectedUpcomingMatch() {
        if (selectedUpcomingMatch == null) {
            selectedUpcomingMatch = new UpcomingMatch();
        }
        return selectedUpcomingMatch;
    }

    public void saveUpcomingMatch() {
        try {
            if (selectedUpcomingMatch.getId() == null) {
                upcomingMatchFacade.create(selectedUpcomingMatch);
                addSuccessMessage("Upcoming match created successfully");
            } else {
                upcomingMatchFacade.edit(selectedUpcomingMatch);
                addSuccessMessage("Upcoming match updated successfully");
            }
            selectedUpcomingMatch = new UpcomingMatch();
        } catch (Exception e) {
            addErrorMessage("Error saving upcoming match: " + e.getMessage());
        }
    }

    public void deleteUpcomingMatch(UpcomingMatch match) {
        try {
            upcomingMatchFacade.remove(match);
            addSuccessMessage("Upcoming match deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting upcoming match: " + e.getMessage());
        }
    }

    public List<LeagueStanding> getStandings() {
        try {
            return leagueStandingFacade.findAllOrdered();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void prepareNewStanding() {
        selectedStanding = new LeagueStanding();
    }

    public void setSelectedStanding(LeagueStanding standing) {
        this.selectedStanding = standing;
    }

    public LeagueStanding getSelectedStanding() {
        if (selectedStanding == null) {
            selectedStanding = new LeagueStanding();
        }
        return selectedStanding;
    }

    public void saveStanding() {
        try {
            if (selectedStanding.getId() == null) {
                leagueStandingFacade.create(selectedStanding);
                addSuccessMessage("Standing created successfully");
            } else {
                leagueStandingFacade.edit(selectedStanding);
                addSuccessMessage("Standing updated successfully");
            }
            selectedStanding = new LeagueStanding();
        } catch (Exception e) {
            addErrorMessage("Error saving standing: " + e.getMessage());
        }
    }

    public void deleteStanding(LeagueStanding standing) {
        try {
            leagueStandingFacade.remove(standing);
            addSuccessMessage("Standing deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting standing: " + e.getMessage());
        }
    }

    public List<TransferNews> getTransfers() {
        try {
            if (transferNewsFacade == null) {
                System.out.println("ERROR: transferNewsFacade is NULL!");
                return new ArrayList<>();
            }
            List<TransferNews> result = transferNewsFacade.findAll();
            System.out.println("getTransfers() returned " + (result != null ? result.size() : "null") + " items");
            return result != null ? result : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void prepareNewTransfer() {
        selectedTransfer = new TransferNews();
        selectedTransfer.setTransferDate(new Date());
    }

    public void setSelectedTransfer(TransferNews transfer) {
        this.selectedTransfer = transfer;
    }

    public TransferNews getSelectedTransfer() {
        if (selectedTransfer == null) {
            selectedTransfer = new TransferNews();
        }
        return selectedTransfer;
    }

    public void saveTransfer() {
        try {
            System.out.println("saveTransfer() called");
            System.out.println("transferNewsFacade is " + (transferNewsFacade != null ? "NOT NULL" : "NULL"));
            System.out.println("selectedTransfer is " + (selectedTransfer != null ? "NOT NULL" : "NULL"));
            
            // Check if facade is available
            if (transferNewsFacade == null) {
                addErrorMessage("Transfer service not available. Please restart the server.");
                return;
            }
            
            if (selectedTransfer == null) {
                addErrorMessage("No transfer data to save");
                return;
            }
            
            System.out.println("Player Name: " + selectedTransfer.getPlayerName());
            System.out.println("Transfer Type: " + selectedTransfer.getTransferType());
            
            // Validate required fields
            if (selectedTransfer.getPlayerName() == null || selectedTransfer.getPlayerName().trim().isEmpty()) {
                addErrorMessage("Player name is required");
                return;
            }
            if (selectedTransfer.getTransferType() == null || selectedTransfer.getTransferType().trim().isEmpty()) {
                addErrorMessage("Transfer type is required");
                return;
            }
            
            if (selectedTransfer.getId() == null) {
                // Set created_at for new transfers
                selectedTransfer.setCreatedAt(new Date());
                // Set default values if null
                if (selectedTransfer.getIsFeatured() == null) {
                    selectedTransfer.setIsFeatured(false);
                }
                if (selectedTransfer.getTransferDate() == null) {
                    selectedTransfer.setTransferDate(new Date());
                }
                System.out.println("Creating new transfer...");
                transferNewsFacade.create(selectedTransfer);
                System.out.println("Transfer created successfully!");
                addSuccessMessage("Transfer news created successfully");
            } else {
                System.out.println("Updating transfer...");
                transferNewsFacade.edit(selectedTransfer);
                System.out.println("Transfer updated successfully!");
                addSuccessMessage("Transfer news updated successfully");
            }
            selectedTransfer = new TransferNews();
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage();
            if (errorMsg == null && e.getCause() != null) {
                errorMsg = e.getCause().getMessage();
            }
            addErrorMessage("Error saving transfer news: " + (errorMsg != null ? errorMsg : "Unknown database error"));
        }
    }

    public void deleteTransfer(TransferNews transfer) {
        try {
            transferNewsFacade.remove(transfer);
            addSuccessMessage("Transfer news deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting transfer news: " + e.getMessage());
        }
    }

    public List<ClubAchievement> getAchievements() {
        try {
            return achievementFacade.findAll();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void prepareNewAchievement() {
        selectedAchievement = new ClubAchievement();
    }

    public void setSelectedAchievement(ClubAchievement achievement) {
        this.selectedAchievement = achievement;
    }

    public ClubAchievement getSelectedAchievement() {
        if (selectedAchievement == null) {
            selectedAchievement = new ClubAchievement();
        }
        return selectedAchievement;
    }

    public void saveAchievement() {
        try {
            if (selectedAchievement.getId() == null) {
                achievementFacade.create(selectedAchievement);
                addSuccessMessage("Achievement created successfully");
            } else {
                achievementFacade.edit(selectedAchievement);
                addSuccessMessage("Achievement updated successfully");
            }
            selectedAchievement = new ClubAchievement();
        } catch (Exception e) {
            addErrorMessage("Error saving achievement: " + e.getMessage());
        }
    }

    public void deleteAchievement(ClubAchievement achievement) {
        try {
            achievementFacade.remove(achievement);
            addSuccessMessage("Achievement deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting achievement: " + e.getMessage());
        }
    }

    public List<TicketCategory> getTicketCategories() {
        try {
            return ticketCategoryFacade.findAll();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void prepareNewTicketCategory() {
        selectedTicketCategory = new TicketCategory();
    }

    public void setSelectedTicketCategory(TicketCategory category) {
        this.selectedTicketCategory = category;
    }

    public TicketCategory getSelectedTicketCategory() {
        if (selectedTicketCategory == null) {
            selectedTicketCategory = new TicketCategory();
        }
        return selectedTicketCategory;
    }

    public void saveTicketCategory() {
        try {
            // Also save the match date if match is selected
            if (selectedTicketCategory.getMatch() != null) {
                upcomingMatchFacade.edit(selectedTicketCategory.getMatch());
            }
            
            if (selectedTicketCategory.getId() == null) {
                ticketCategoryFacade.create(selectedTicketCategory);
                addSuccessMessage("Ticket category created successfully");
            } else {
                ticketCategoryFacade.edit(selectedTicketCategory);
                addSuccessMessage("Ticket category updated successfully");
            }
            selectedTicketCategory = new TicketCategory();
        } catch (Exception e) {
            addErrorMessage("Error saving ticket category: " + e.getMessage());
        }
    }

    public void deleteTicketCategory(TicketCategory category) {
        try {
            // Check if category has ticket orders
            if (category.getTicketOrderList() != null && !category.getTicketOrderList().isEmpty()) {
                addErrorMessage("Cannot delete: This category has " + category.getTicketOrderList().size() + " ticket orders. Delete the orders first.");
                return;
            }
            // Re-fetch to ensure we have the latest from database
            TicketCategory toDelete = ticketCategoryFacade.find(category.getId());
            if (toDelete != null) {
                ticketCategoryFacade.remove(toDelete);
                addSuccessMessage("Ticket category deleted successfully");
            } else {
                addErrorMessage("Ticket category not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage();
            if (msg != null && msg.contains("foreign key constraint")) {
                addErrorMessage("Cannot delete: This category has ticket orders linked to it");
            } else {
                addErrorMessage("Error deleting ticket category: " + (msg != null ? msg : "Database constraint error"));
            }
        }
    }

    public List<ContactMessage> getMessages() {
        try {
            return contactMessageFacade.findAll();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void deleteMessage(ContactMessage message) {
        try {
            contactMessageFacade.remove(message);
            addSuccessMessage("Message deleted successfully");
        } catch (Exception e) {
            addErrorMessage("Error deleting message: " + e.getMessage());
        }
    }

    public void markAsRead(ContactMessage message) {
        try {
            message.setIsRead(true);
            contactMessageFacade.edit(message);
        } catch (Exception e) {
            addErrorMessage("Error updating message: " + e.getMessage());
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
}
