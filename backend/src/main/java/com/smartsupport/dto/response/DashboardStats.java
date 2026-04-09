package com.smartsupport.dto.response;

import java.util.List;
import java.util.Map;

public class DashboardStats {

    private long totalTickets;
    private long openTickets;
    private long inProgressTickets;
    private long resolvedTickets;
    private long closedTickets;
    private long urgentTickets;
    private long highTickets;
    private long mediumTickets;
    private long lowTickets;
    private long totalClients;
    private long totalAgents;
    private long totalUsers;
    private long aiHandledTickets;
    private long aiMessages;
    private long ticketsLast7Days;
    private long ticketsLast30Days;
    private Map<String, Long> ticketsByStatus;
    private Map<String, Long> ticketsByPriority;
    private List<DailyCount> ticketsPerDay;

    public DashboardStats() {}

    private DashboardStats(Builder b) {
        this.totalTickets      = b.totalTickets;
        this.openTickets       = b.openTickets;
        this.inProgressTickets = b.inProgressTickets;
        this.resolvedTickets   = b.resolvedTickets;
        this.closedTickets     = b.closedTickets;
        this.urgentTickets     = b.urgentTickets;
        this.highTickets       = b.highTickets;
        this.mediumTickets     = b.mediumTickets;
        this.lowTickets        = b.lowTickets;
        this.totalClients      = b.totalClients;
        this.totalAgents       = b.totalAgents;
        this.totalUsers        = b.totalUsers;
        this.aiHandledTickets  = b.aiHandledTickets;
        this.aiMessages        = b.aiMessages;
        this.ticketsLast7Days  = b.ticketsLast7Days;
        this.ticketsLast30Days = b.ticketsLast30Days;
        this.ticketsByStatus   = b.ticketsByStatus;
        this.ticketsByPriority = b.ticketsByPriority;
        this.ticketsPerDay     = b.ticketsPerDay;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public long getTotalTickets()                              { return totalTickets; }
    public void setTotalTickets(long v)                        { this.totalTickets = v; }

    public long getOpenTickets()                               { return openTickets; }
    public void setOpenTickets(long v)                         { this.openTickets = v; }

    public long getInProgressTickets()                         { return inProgressTickets; }
    public void setInProgressTickets(long v)                   { this.inProgressTickets = v; }

    public long getResolvedTickets()                           { return resolvedTickets; }
    public void setResolvedTickets(long v)                     { this.resolvedTickets = v; }

    public long getClosedTickets()                             { return closedTickets; }
    public void setClosedTickets(long v)                       { this.closedTickets = v; }

    public long getUrgentTickets()                             { return urgentTickets; }
    public void setUrgentTickets(long v)                       { this.urgentTickets = v; }

    public long getHighTickets()                               { return highTickets; }
    public void setHighTickets(long v)                         { this.highTickets = v; }

    public long getMediumTickets()                             { return mediumTickets; }
    public void setMediumTickets(long v)                       { this.mediumTickets = v; }

    public long getLowTickets()                                { return lowTickets; }
    public void setLowTickets(long v)                          { this.lowTickets = v; }

    public long getTotalClients()                              { return totalClients; }
    public void setTotalClients(long v)                        { this.totalClients = v; }

    public long getTotalAgents()                               { return totalAgents; }
    public void setTotalAgents(long v)                         { this.totalAgents = v; }

    public long getTotalUsers()                                { return totalUsers; }
    public void setTotalUsers(long v)                          { this.totalUsers = v; }

    public long getAiHandledTickets()                          { return aiHandledTickets; }
    public void setAiHandledTickets(long v)                    { this.aiHandledTickets = v; }

    public long getAiMessages()                                { return aiMessages; }
    public void setAiMessages(long v)                          { this.aiMessages = v; }

    public long getTicketsLast7Days()                          { return ticketsLast7Days; }
    public void setTicketsLast7Days(long v)                    { this.ticketsLast7Days = v; }

    public long getTicketsLast30Days()                         { return ticketsLast30Days; }
    public void setTicketsLast30Days(long v)                   { this.ticketsLast30Days = v; }

    public Map<String, Long> getTicketsByStatus()                          { return ticketsByStatus; }
    public void setTicketsByStatus(Map<String, Long> ticketsByStatus)      { this.ticketsByStatus = ticketsByStatus; }

    public Map<String, Long> getTicketsByPriority()                        { return ticketsByPriority; }
    public void setTicketsByPriority(Map<String, Long> ticketsByPriority)  { this.ticketsByPriority = ticketsByPriority; }

    public List<DailyCount> getTicketsPerDay()                     { return ticketsPerDay; }
    public void setTicketsPerDay(List<DailyCount> ticketsPerDay)   { this.ticketsPerDay = ticketsPerDay; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private long totalTickets, openTickets, inProgressTickets, resolvedTickets, closedTickets;
        private long urgentTickets, highTickets, mediumTickets, lowTickets;
        private long totalClients, totalAgents, totalUsers;
        private long aiHandledTickets, aiMessages;
        private long ticketsLast7Days, ticketsLast30Days;
        private Map<String, Long> ticketsByStatus;
        private Map<String, Long> ticketsByPriority;
        private List<DailyCount> ticketsPerDay;

        private Builder() {}

        public Builder totalTickets(long v)                                    { this.totalTickets = v; return this; }
        public Builder openTickets(long v)                                     { this.openTickets = v; return this; }
        public Builder inProgressTickets(long v)                               { this.inProgressTickets = v; return this; }
        public Builder resolvedTickets(long v)                                 { this.resolvedTickets = v; return this; }
        public Builder closedTickets(long v)                                   { this.closedTickets = v; return this; }
        public Builder urgentTickets(long v)                                   { this.urgentTickets = v; return this; }
        public Builder highTickets(long v)                                     { this.highTickets = v; return this; }
        public Builder mediumTickets(long v)                                   { this.mediumTickets = v; return this; }
        public Builder lowTickets(long v)                                      { this.lowTickets = v; return this; }
        public Builder totalClients(long v)                                    { this.totalClients = v; return this; }
        public Builder totalAgents(long v)                                     { this.totalAgents = v; return this; }
        public Builder totalUsers(long v)                                      { this.totalUsers = v; return this; }
        public Builder aiHandledTickets(long v)                                { this.aiHandledTickets = v; return this; }
        public Builder aiMessages(long v)                                      { this.aiMessages = v; return this; }
        public Builder ticketsLast7Days(long v)                                { this.ticketsLast7Days = v; return this; }
        public Builder ticketsLast30Days(long v)                               { this.ticketsLast30Days = v; return this; }
        public Builder ticketsByStatus(Map<String, Long> v)                    { this.ticketsByStatus = v; return this; }
        public Builder ticketsByPriority(Map<String, Long> v)                  { this.ticketsByPriority = v; return this; }
        public Builder ticketsPerDay(List<DailyCount> v)                       { this.ticketsPerDay = v; return this; }

        public DashboardStats build() { return new DashboardStats(this); }
    }

    // ── Nested ───────────────────────────────────────────────────────────────

    public static class DailyCount {
        private String date;
        private long count;

        public DailyCount() {}

        public DailyCount(String date, long count) {
            this.date  = date;
            this.count = count;
        }

        public String getDate()                { return date; }
        public void setDate(String date)       { this.date = date; }

        public long getCount()                 { return count; }
        public void setCount(long count)       { this.count = count; }
    }
}
