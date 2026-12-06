package kz.cinema.service;

import kz.cinema.dao.CrudDao;

import java.util.List;

/**
 * Общая бизнес-логика: проверить данные, сохранить через DAO, сообщить об изменении.
 * Сервис зависит от интерфейса CrudDao, а не от JDBC (принцип инверсии зависимостей).
 */
public abstract class CrudService<T> {

    private final CrudDao<T> dao;
    private final DataChangeNotifier notifier;

    protected CrudService(CrudDao<T> dao, DataChangeNotifier notifier) {
        this.dao = dao;
        this.notifier = notifier;
    }

    /** Проверяет новую запись и возвращает её в готовом для сохранения виде. */
    protected abstract T prepareNew(T entity);

    /** То же для изменённой записи. old содержит запись до изменения. */
    protected abstract T prepareChanged(T entity, T old);

    protected abstract int idOf(T entity);

    public int add(T entity) {
        int id = dao.create(prepareNew(entity));
        notifier.notifyChanged();
        return id;
    }

    /** Пустая строка поиска означает «показать всё». */
    public List<T> find(String text) {
        return text == null || text.isBlank() ? dao.findAll() : dao.search(text.trim());
    }

    public T getById(int id) {
        return dao.findById(id).orElseThrow(() -> notFound(id));
    }

    public void update(T entity) {
        T old = getById(idOf(entity));
        if (!dao.update(prepareChanged(entity, old))) {
            throw notFound(idOf(entity));
        }
        notifier.notifyChanged();
    }

    public void delete(int id) {
        if (!dao.delete(id)) {
            throw notFound(id);
        }
        notifier.notifyChanged();
    }

    private static ValidationException notFound(int id) {
        return new ValidationException("Запись с ID " + id + " не найдена.");
    }
}
