package gui;

import java.awt.Component;
import java.awt.Dialog;
import javax.swing.JDialog;
import javax.swing.JOptionPane;

// same as JOptionPane.showMessageDialog, but it only blocks the window it was opened from
// the normal popup blocks every window, so one user's popup froze everyone else
class Popup {

    static void show(Component parent, String message) {
        show(parent, message, "Message", JOptionPane.INFORMATION_MESSAGE);
    }

    static void show(Component parent, String message, String title, int type) {
        JOptionPane pane = new JOptionPane(message, type);
        JDialog dialog = pane.createDialog(parent, title);

        dialog.setModalityType(Dialog.ModalityType.DOCUMENT_MODAL);
        dialog.setVisible(true);
        dialog.dispose();
    }
}
