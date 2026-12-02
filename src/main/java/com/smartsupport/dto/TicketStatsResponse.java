package com.smartsupport.dto;

import com.smartsupport.entity.Ticket;
import java.util.List;
import java.util.Map;

public class TicketStatsResponse {

    private long totalTickets;
    private long openTickets;
    private long inProgressTickets;
    private long resolvedTickets;
    private long highPriorityTickets;
    private Map<String, Long> categoryStats;
    private Map<String, Long> priorityStats;
    private Map<String, Long> statusStats;
    private Map<String, Long> departmentStats;
    private List<Ticket> recentTickets;

    public TicketStatsResponse() {
    }

    public long getTotalTickets() {
        return totalTickets;
    }

    public void setTotalTickets(long totalTickets) {
        this.totalTickets = totalTickets;
    }

    public long getOpenTickets() {
        return openTickets;
    }

    public void setOpenTickets(long openTickets) {
        this.openTickets = openTickets;
    }

    public long getInProgressTickets() {
        return inProgressTickets;
    }

    public void setInProgressTickets(long inProgressTickets) {
        this.inProgressTickets = inProgressTickets;
    }

    public long getResolvedTickets() {
        return resolvedTickets;
    }

    public void setResolvedTickets(long resolvedTickets) {
        this.resolvedTickets = resolvedTickets;
    }

    public long getHighPriorityTickets() {
        return highPriorityTickets;
    }

    public void setHighPriorityTickets(long highPriorityTickets) {
        this.highPriorityTickets = highPriorityTickets;
    }

    public Map<String, Long> getCategoryStats() {
        return categoryStats;
    }

    public void setCategoryStats(Map<String, Long> categoryStats) {
        this.categoryStats = categoryStats;
    }

    public Map<String, Long> getPriorityStats() {
        return priorityStats;
    }

    public void setPriorityStats(Map<String, Long> priorityStats) {
        this.priorityStats = priorityStats;
    }

    public Map<String, Long> getStatusStats() {
        return statusStats;
    }

    public void setStatusStats(Map<String, Long> statusStats) {
        this.statusStats = statusStats;
    }

    public Map<String, Long> getDepartmentStats() {
        return departmentStats;
    }

    public void setDepartmentStats(Map<String, Long> departmentStats) {
        this.departmentStats = departmentStats;
    }

    public List<Ticket> getRecentTickets() {
        return recentTickets;
    }

    public void setRecentTickets(List<Ticket> recentTickets) {
        this.recentTickets = recentTickets;
    }
}
