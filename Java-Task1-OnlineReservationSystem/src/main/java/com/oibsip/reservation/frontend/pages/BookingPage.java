package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.booking.Booking;
import com.oibsip.reservation.backend.booking.BookingRequest;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.backend.booking.TravelClass;
import com.oibsip.reservation.backend.trains.Train;
import com.oibsip.reservation.backend.trains.TrainRepository;
import com.oibsip.reservation.frontend.shared.Form;
import com.oibsip.reservation.frontend.shared.Page;
import com.oibsip.reservation.frontend.shared.RouteMap;
import com.oibsip.reservation.frontend.shared.TicketView;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Optional;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Second step of a booking: the passenger and the chosen train. */
public class BookingPage extends Page {
    private final TrainRepository trains;
    private final RouteMap map = new RouteMap();
    private final Form form = new Form("Passenger and train");
    private final JTextField passenger = new JTextField();
    private final JTextField trainNumber = new JTextField();
    private final JTextField trainName = new JTextField();
    private final JComboBox<TravelClass> travelClass = new JComboBox<>(TravelClass.values());
    private final JTextField date = new JTextField();
    private final JComboBox<String> source = new JComboBox<>();
    private final JComboBox<String> destination = new JComboBox<>();
    private Train shown;

    /** `start` holds what was chosen on the search page. */
    public BookingPage(String username, BookingRequest start, TrainRepository trains, BookingService bookings,
            Runnable onBooked) {
        super("Passenger details");
        this.trains = trains;
        trainName.setEditable(false);
        trainName.setFocusable(false);
        date.putClientProperty("JTextField.placeholderText", "DD-MM-YYYY");

        form.addField("Passenger name", passenger);
        form.addRow(pair(Form.labelled("Train number", trainNumber), Form.labelled("Train name", trainName)), 12);
        form.addRow(pair(Form.labelled("Class", travelClass), Form.labelled("Date of journey", date)), 12);
        form.addRow(pair(Form.labelled("From", source), Form.labelled("To", destination)), 12);
        JButton book = new JButton("Book ticket");
        form.finish(book);
        setDefaultButton(book);
        JPanel row = new JPanel(new BorderLayout(18, 0));
        row.setOpaque(false);
        row.add(form);
        row.add(map, BorderLayout.EAST);
        addRow(row, 0);

        trainNumber.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { fillTrain(); }
            @Override public void removeUpdate(DocumentEvent e) { fillTrain(); }
            @Override public void changedUpdate(DocumentEvent e) { fillTrain(); }
        });
        source.addActionListener(event -> drawRoute());
        destination.addActionListener(event -> drawRoute());
        book.addActionListener(event -> form.attempt(() -> {
            Booking booking = bookings.book(username, readForm());
            JOptionPane.showMessageDialog(this, new TicketView(booking), "Booking confirmed", JOptionPane.PLAIN_MESSAGE);
            onBooked.run();
        }));

        travelClass.setSelectedItem(start.travelClass());
        date.setText(start.journeyDate());
        trainNumber.setText(start.trainNumber());
        if (start.source() != null) {
            source.setSelectedItem(start.source());
            destination.setSelectedItem(start.destination());
        }
    }

    /** Fills in the train name and its stations as soon as the number is recognised. */
    private void fillTrain() {
        form.attempt(() -> {
            String number = trainNumber.getText().strip();
            Optional<Train> train = number.matches("\\d{5}") ? trains.find(Integer.parseInt(number)) : Optional.empty();
            trainName.setText(train.map(Train::name).orElse(""));
            List<String> route = train.map(Train::route).orElse(List.of());
            source.setModel(new DefaultComboBoxModel<>(route.toArray(String[]::new)));
            destination.setModel(new DefaultComboBoxModel<>(route.toArray(String[]::new)));
            destination.setSelectedIndex(route.size() - 1);
            shown = train.orElse(null);
            drawRoute();
        });
    }

    private void drawRoute() {
        map.show(shown, (String) source.getSelectedItem(), (String) destination.getSelectedItem());
    }

    private BookingRequest readForm() {
        return new BookingRequest(passenger.getText(), trainNumber.getText(),
                (TravelClass) travelClass.getSelectedItem(), date.getText(),
                (String) source.getSelectedItem(), (String) destination.getSelectedItem());
    }

    private static JPanel pair(JPanel left, JPanel right) {
        JPanel pair = new JPanel(new GridLayout(1, 2, 16, 0));
        pair.setOpaque(false);
        pair.add(left);
        pair.add(right);
        return pair;
    }
}
