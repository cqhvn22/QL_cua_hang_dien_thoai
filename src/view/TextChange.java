package view;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

record TextChange(Runnable thaoTac) implements DocumentListener {
    public void insertUpdate(DocumentEvent suKien) {
        thaoTac.run();
    }

    public void removeUpdate(DocumentEvent suKien) {
        thaoTac.run();
    }

    public void changedUpdate(DocumentEvent suKien) {
        thaoTac.run();
    }
}
