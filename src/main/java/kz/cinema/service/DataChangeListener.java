package kz.cinema.service;

/** Паттерн Observer: тот, кому нужно знать об изменении данных. */
public interface DataChangeListener {

    void onDataChanged();
}
