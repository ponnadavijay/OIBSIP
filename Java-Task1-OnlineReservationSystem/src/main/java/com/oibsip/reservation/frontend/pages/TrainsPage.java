package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.trains.TrainRepository;
import com.oibsip.reservation.frontend.shared.Card;
import com.oibsip.reservation.frontend.shared.Page;
import java.awt.BorderLayout;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Lists the trains and their stops for an admin. */
public class TrainsPage extends Page {
    public TrainsPage(TrainRepository trains) {
        super("Trains");
        DefaultTableModel model = new DefaultTableModel(new String[] {"Number", "Name", "Route"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        trains.findAll().forEach(t -> model.addRow(new Object[] {String.valueOf(t.number()), t.name(), String.join("  →  ", t.route())}));
        JTable table = new JTable(model);
        table.getColumnModel().getColumn(0).setMaxWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(560);
        Card card = new Card(new BorderLayout());
        card.add(table.getTableHeader(), BorderLayout.NORTH);
        card.add(table);
        addRow(card, 0);
    }
}
