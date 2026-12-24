package view;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

record TextChange(Runnable action) implements DocumentListener {
    public void insertUpdate(DocumentEvent event) { action.run(); }
    public void removeUpdate(DocumentEvent event) { action.run(); }
    public void changedUpdate(DocumentEvent event) { action.run(); }
}
