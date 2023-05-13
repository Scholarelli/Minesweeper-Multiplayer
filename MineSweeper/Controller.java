package MineSweeper;

import javax.swing.*;

public interface Controller {
    JFrame getNewView();
    void disposeOfView();
}