package vo;

import lombok.Data;

import java.util.List;

@Data
public class TravelRecommendVO {
    private boolean success;
    private String city;
    private int days;
    private int totalBudget;
    private List<DailyItinerary> dailyItinerary;
    private BudgetBreakdown budgetBreakdown;
    private List<String> tips;
    private List<String> warnings;

    @Data
    public static class DailyItinerary {
        private int day;
        private String date;
        private ScheduleItem morning;
        private ScheduleItem afternoon;
        private ScheduleItem evening;
    }

    @Data
    public static class ScheduleItem {
        private String spot;
        private String duration;
        private String ticket;
        private String transportation;
        private String description;
    }

    @Data
    public static class BudgetBreakdown {
        private int accommodation;
        private int food;
        private int transportation;
        private int tickets;
        private int other;
    }
}