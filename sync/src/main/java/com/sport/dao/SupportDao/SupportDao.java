package com.sport.dao.SupportDao;

import com.sport.model.SupportModel.SupportModel;

import java.util.ArrayList;

public class SupportDao {
    private static final ArrayList<SupportModel> ticketList = new ArrayList<>();

    public static void add(SupportModel ticket) {
        ticketList.add(0, ticket);
    }

    public static ArrayList<SupportModel> getAll() {
        return ticketList;
    }

    public static void markResolved(String ticketId) {
        for (SupportModel ticket : ticketList) {
            if (ticket.getTicketId() != null && ticket.getTicketId().equals(ticketId)) {
                ticket.setStatus("RESOLVED");
                return;
            }
        }
    }
}
