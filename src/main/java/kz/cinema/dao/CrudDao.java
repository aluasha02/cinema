package kz.cinema.dao;

import java.util.List;
import java.util.Optional;

/** Общие операции CRUD для любой таблицы. */
public interface CrudDao<T> {

    /** Create: добавляет запись и возвращает её id. */
    int create(T entity);

    /** Read: все записи. */
    List<T> findAll();

    /** Read: одна запись по id. */
    Optional<T> findById(int id);

    /** Read: поиск по части текста. */
    List<T> search(String text);

    /** Update: возвращает false, если записи с таким id нет. */
    boolean update(T entity);

    /** Delete: возвращает false, если записи с таким id нет. */
    boolean delete(int id);
}
