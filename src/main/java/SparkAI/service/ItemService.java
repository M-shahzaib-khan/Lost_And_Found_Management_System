package SparkAI.service;

import SparkAI.dao.FoundItemDAO;
import SparkAI.dao.ItemMatchDAO;
import SparkAI.dao.LostItemDAO;
import SparkAI.model.FoundItem;
import SparkAI.model.ItemMatch;
import SparkAI.model.LostItem;

import java.time.LocalDate;
import java.util.List;

/**
 * ItemService — business logic for Sprint 2:
 * report lost/found items, search, automatic matching.
 */
public class ItemService {

    private final LostItemDAO  lostDAO  = new LostItemDAO();
    private final FoundItemDAO foundDAO = new FoundItemDAO();
    private final ItemMatchDAO matchDAO = new ItemMatchDAO();

    public static final String[] CATEGORIES = {
        "Electronics", "Clothing", "Bags & Wallets",
        "Books & Stationery", "Keys", "ID / Cards",
        "Jewellery", "Sports Equipment", "Other"
    };

    // ── Enums ─────────────────────────────────────────────────────────────────

    public enum ReportResult { SUCCESS, EMPTY_FIELDS, INVALID_DATE, DB_ERROR }

    // ── Report Lost Item ──────────────────────────────────────────────────────

    public ReportResult reportLostItem(int userId, String title, String category,
                                       String description, String location, LocalDate dateLost) {
        if (isBlank(title) || isBlank(category) || isBlank(location) || dateLost == null)
            return ReportResult.EMPTY_FIELDS;
        if (dateLost.isAfter(LocalDate.now()))
            return ReportResult.INVALID_DATE;

        LostItem item = new LostItem(userId, title.trim(), category, description, location.trim(), dateLost);
        if (!lostDAO.create(item)) return ReportResult.DB_ERROR;

        // Auto-match after reporting
        autoMatch(item);
        return ReportResult.SUCCESS;
    }

    // ── Report Found Item ─────────────────────────────────────────────────────

    public ReportResult reportFoundItem(int userId, String title, String category,
                                        String description, String location, LocalDate dateFound) {
        if (isBlank(title) || isBlank(category) || isBlank(location) || dateFound == null)
            return ReportResult.EMPTY_FIELDS;
        if (dateFound.isAfter(LocalDate.now()))
            return ReportResult.INVALID_DATE;

        FoundItem item = new FoundItem(userId, title.trim(), category, description, location.trim(), dateFound);
        if (!foundDAO.create(item)) return ReportResult.DB_ERROR;

        // Auto-match after reporting
        autoMatchFound(item);
        return ReportResult.SUCCESS;
    }

    // ── Search ────────────────────────────────────────────────────────────────

    public List<LostItem>  searchLost(String keyword)  { return lostDAO.searchByKeyword(keyword); }
    public List<FoundItem> searchFound(String keyword) { return foundDAO.searchByKeyword(keyword); }
    public List<LostItem>  getAllLost()                 { return lostDAO.getAll(); }
    public List<FoundItem> getAllFound()                { return foundDAO.getAll(); }
    public List<LostItem>  getMyLost(int userId)        { return lostDAO.getByUser(userId); }
    public List<FoundItem> getMyFound(int userId)       { return foundDAO.getByUser(userId); }
    public List<ItemMatch> getAllMatches()               { return matchDAO.getAll(); }

    public boolean deleteLostItem(int id)  { return lostDAO.delete(id); }
    public boolean deleteFoundItem(int id) { return foundDAO.delete(id); }

    public boolean confirmMatch(int matchId, int lostId, int foundId) {
        matchDAO.updateStatus(matchId, ItemMatch.Status.CONFIRMED);
        lostDAO.updateStatus(lostId, LostItem.Status.MATCHED);
        foundDAO.updateStatus(foundId, FoundItem.Status.CLAIMED);
        return true;
    }

    public boolean rejectMatch(int matchId) {
        return matchDAO.updateStatus(matchId, ItemMatch.Status.REJECTED);
    }

    // ── Auto Matching Engine ──────────────────────────────────────────────────

    /**
     * When a lost item is reported, compare against all available found items.
     * Scoring: +50 same category, +30 title word overlap, +20 location match.
     */
    private void autoMatch(LostItem lost) {
        for (FoundItem found : foundDAO.getAll()) {
            if (found.getStatus() != FoundItem.Status.AVAILABLE) continue;
            if (matchDAO.matchExists(lost.getId(), found.getId())) continue;
            int score = computeScore(lost.getTitle(), lost.getCategory(), lost.getLocation(),
                                     found.getTitle(), found.getCategory(), found.getLocation());
            if (score >= 30) {
                matchDAO.create(new ItemMatch(lost.getId(), found.getId(), score));
                System.out.println("[Match] Lost '" + lost.getTitle() + "' ↔ Found '" + found.getTitle() + "' score=" + score);
            }
        }
    }

    private void autoMatchFound(FoundItem found) {
        for (LostItem lost : lostDAO.getAll()) {
            if (lost.getStatus() != LostItem.Status.OPEN) continue;
            if (matchDAO.matchExists(lost.getId(), found.getId())) continue;
            int score = computeScore(lost.getTitle(), lost.getCategory(), lost.getLocation(),
                                     found.getTitle(), found.getCategory(), found.getLocation());
            if (score >= 30) {
                matchDAO.create(new ItemMatch(lost.getId(), found.getId(), score));
            }
        }
    }

    private int computeScore(String lostTitle, String lostCat, String lostLoc,
                              String foundTitle, String foundCat, String foundLoc) {
        int score = 0;
        if (lostCat != null && lostCat.equalsIgnoreCase(foundCat)) score += 50;
        if (lostLoc != null && foundLoc != null &&
            lostLoc.toLowerCase().contains(foundLoc.toLowerCase().strip())) score += 20;
        // word overlap in title
        if (lostTitle != null && foundTitle != null) {
            String[] lw = lostTitle.toLowerCase().split("\\s+");
            String ft = foundTitle.toLowerCase();
            for (String w : lw) if (w.length() > 2 && ft.contains(w)) score += 15;
        }
        return Math.min(score, 100);
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}
