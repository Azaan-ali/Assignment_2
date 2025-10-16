package org.example.customComponents.table;

import javax.swing.*;
import javax.swing.table.TableModel;

public class CustomTable extends JScrollPane {
    private JTable table;

    public CustomTable(TableModel model) {
        table = new JTable(model);
        setViewportView(table);
    }

    public JTable getTable() { return table; }

    public void setModel(TableModel model) {
        table.setModel(model);
    }
}
