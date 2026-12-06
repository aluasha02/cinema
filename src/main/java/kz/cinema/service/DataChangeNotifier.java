package kz.cinema.service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Паттерн Observer: рассылает подписчикам сообщение об изменении данных.
 * Благодаря этому сервисы ничего не знают об окнах, а вкладки обновляются сами.
 */
public class DataChangeNotifier {

    // Потокобезопасный список: сообщения приходят из фоновых потоков
    private final List<DataChangeListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(DataChangeListener listener) {
        listeners.add(listener);
    }

    public void notifyChanged() {
        for (DataChangeListener listener : listeners) {
            listener.onDataChanged();
        }
    }
}
