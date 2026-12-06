package kz.cinema.ui.gui;

import kz.cinema.service.ValidationException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/** Окно ввода. При ошибке остаётся открытым, чтобы введённое не пропало. */
abstract class FormDialog extends JDialog {

    private final JPanel fields = new JPanel(new GridBagLayout());
    private final JButton saveButton = new JButton("Сохранить");
    private int rowCount;

    protected FormDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> save());
        getRootPane().setDefaultButton(saveButton);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(saveButton);
        buttons.add(cancelButton);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(fields, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
    }

    /** Читает поля и возвращает операцию сохранения, которая выполнится в фоне. */
    protected abstract Runnable readForm();

    protected void addField(String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = rowCount++;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.NORTHWEST;
        fields.add(new JLabel(label), c);
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        fields.add(field, c);
    }

    void open() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void save() {
        Runnable operation;
        try {
            operation = readForm();
        } catch (ValidationException e) {
            Dialogs.error(this, e.getMessage());
            return;
        }
        saveButton.setEnabled(false); // защита от двойного нажатия
        Background.run(() -> {
            operation.run();
            return null;
        }, done -> dispose(), error -> {
            saveButton.setEnabled(true);
            Dialogs.error(this, error);
        });
    }
}
