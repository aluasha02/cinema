package kz.cinema.ui.gui;

import kz.cinema.model.Hall;
import kz.cinema.model.Seat;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Set;

/** Схема зала: серые места заняты, белые свободны, зелёное выбрано. */
class SeatPicker extends JPanel {

    private static final Color FREE = Color.WHITE;
    private static final Color TAKEN = new Color(190, 190, 190);
    private static final Color SELECTED = new Color(110, 200, 120);

    private Seat selected;

    /** Рисует зал заново. preselected может быть null. */
    void showHall(Hall hall, Set<Seat> taken, Seat preselected) {
        removeAll();
        selected = null;
        setLayout(new GridLayout(hall.rowCount(), hall.seatsPerRow() + 1, 3, 3));
        ButtonGroup group = new ButtonGroup(); // выбрать можно только одно место
        for (int row = 1; row <= hall.rowCount(); row++) {
            add(new JLabel("Ряд " + row, SwingConstants.CENTER));
            for (int number = 1; number <= hall.seatsPerRow(); number++) {
                Seat seat = new Seat(row, number);
                JToggleButton button = createButton(seat, taken.contains(seat));
                group.add(button);
                add(button);
                if (seat.equals(preselected)) {
                    button.setSelected(true);
                }
            }
        }
        revalidate();
        repaint();
    }

    void clear() {
        removeAll();
        selected = null;
        revalidate();
        repaint();
    }

    /** Выбранное место или null. */
    Seat getSelectedSeat() {
        return selected;
    }

    private JToggleButton createButton(Seat seat, boolean isTaken) {
        JToggleButton button = new JToggleButton("" + seat.number());
        button.setPreferredSize(new Dimension(40, 30));
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        button.setBackground(isTaken ? TAKEN : FREE);
        button.setEnabled(!isTaken);
        button.addItemListener(e -> {
            button.setBackground(button.isSelected() ? SELECTED : FREE);
            if (button.isSelected()) {
                selected = seat;
            }
        });
        return button;
    }
}
