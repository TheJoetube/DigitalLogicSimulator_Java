package forms;

import util.Logger;
import util.Logger.Level;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ChipEditor extends JFrame {
    private JPanel contentPane;
    private JMenuBar menuBar;

    public ChipEditor() {
        setTitle("Editor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(contentPane);
        pack();

        setLocationRelativeTo(null);
        setVisible(true);

        setJMenuBar(createMenuBar());
    }

    private JMenuBar createMenuBar() {
        menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem newItem = new JMenuItem("New");
        newItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Logger.log(Level.INFO, getClass().getName(), "newItem.addActionListener", "new");
            }
        });
        JMenuItem closeItem = new JMenuItem("Close");
        closeItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Logger.log(Level.INFO, getClass().getName(), "closeItem.addActionListener", "close");
            }
        });
        fileMenu.add(newItem);
        fileMenu.add(closeItem);

        JMenu testMenu = new JMenu("Test");
        JMenuItem testItem = new JMenuItem("Test");
        testItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Logger.log(Level.INFO, getClass().getName(), "testItem.addActionListener", "test");
            }
        });
        testMenu.add(testItem);

        menuBar.add(fileMenu);
        menuBar.add(testMenu);

        return menuBar;
    }
}
