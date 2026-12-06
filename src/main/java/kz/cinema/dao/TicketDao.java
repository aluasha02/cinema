package kz.cinema.dao;

import kz.cinema.model.Ticket;

import java.util.List;

public interface TicketDao extends CrudDao<Ticket> {

    List<Ticket> findBySession(int sessionId);

    List<Ticket> findByHall(int hallId);
}
