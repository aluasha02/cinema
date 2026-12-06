package kz.cinema.service;

import kz.cinema.dao.CrudDao;
import kz.cinema.dao.TicketDao;
import kz.cinema.model.Hall;
import kz.cinema.model.Ticket;

public class HallService extends CrudService<Hall> {

    private final TicketDao ticketDao;

    public HallService(CrudDao<Hall> hallDao, TicketDao ticketDao, DataChangeNotifier notifier) {
        super(hallDao, notifier);
        this.ticketDao = ticketDao;
    }

    @Override
    protected Hall prepareNew(Hall hall) {
        String name = Check.text(hall.name(), "Название", 50);
        Check.range(hall.rowCount(), "Рядов", 1, 30);
        Check.range(hall.seatsPerRow(), "Мест в ряду", 1, 30);
        return new Hall(hall.id(), name, hall.rowCount(), hall.seatsPerRow());
    }

    @Override
    protected Hall prepareChanged(Hall hall, Hall old) {
        Hall prepared = prepareNew(hall);
        for (Ticket ticket : ticketDao.findByHall(hall.id())) {
            if (!prepared.contains(ticket.seat())) {
                throw new ValidationException("Нельзя уменьшить зал: уже продан билет на " + ticket.seat() + ".");
            }
        }
        return prepared;
    }

    @Override
    protected int idOf(Hall hall) {
        return hall.id();
    }
}
