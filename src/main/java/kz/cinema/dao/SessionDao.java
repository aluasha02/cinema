package kz.cinema.dao;

import kz.cinema.model.Session;

import java.util.List;

public interface SessionDao extends CrudDao<Session> {

    List<Session> findByHall(int hallId);
}
