package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.booking.Booking;
import com.oibsip.reservation.backend.booking.BookingRequest;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.backend.booking.TravelClass;
import com.oibsip.reservation.backend.trains.Train;
import com.oibsip.reservation.backend.trains.TrainRepository;
import com.oibsip.reservation.frontend.shared.Form;
import com.oibsip.reservation.frontend.shared.TicketView;
import com.oibsip.reservation.frontend.styles.Theme;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class ReservationPage extends Form {
    private final TrainRepository trains;
    private final JTextField passenger = new JTextField();
    private final JTextField trainNumber = new JTextField();
    private final JTextField trainName = new JTextField();
    private final JComboBox<TravelClass> travelClass = new JComboBox<>(TravelClass.values());
    private final JTextField date = new JTextField();
    private final JComboBox<String> source = new JComboBox<>();
    private final JComboBox<String> destination = new JComboBox<>();

    public ReservationPage(String username, TrainRepository trains, BookingService bookings) {
        super("Book a ticket");
        this.trains = trains;
        trainName.setEditable(false);
        trainName.setFocusable(false);
        date.putClientProperty("JTextField.placeholderText", "DD-MM-YYYY");
        trainNumber.setToolTipText(availableTrains());

        JButton book = new JButton("Book ticket");
        addField("Passenger name", passenger);
        addField("Train number", trainNumber);
        addField("Train name", trainName);
        addField("Class", travelClass);
        addField("Date of journey", date);
        addField("From", source);
        addField("To", destination);
        JLabel hint = new JLabel(availableTrains());
        hint.setForeground(Theme.MUTED);
        addWide(hint, 4);
        finish(book);

        trainNumber.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { fillTrain(); }
            @Override public void removeUpdate(DocumentEvent e) { fillTrain(); }
            @Override public void changedUpdate(DocumentEvent e) { fillTrain(); }
        });
        book.addActionListener(event -> attempt(() -> {
            Booking booking = bookings.book(username, readForm());
            clear();
            JOptionPane.showMessageDialog(this, new TicketView(booking), "Booking confirmed",
                    JOptionPane.PLAIN_MESSAGE);
        }));
    }

    /** Fills in the train name and its stations as soon as the number is recognised. */
    private void fillTrain() {
        attempt(() -> {
            String number = trainNumber.getText().strip();
            Optional<Train> train = number.matches("\\d{5}") ? trains.find(Integer.parseInt(number)) : Optional.empty();
            trainName.setText(train.map(Train::name).orElse(""));
            List<String> route = train.map(Train::route).orElse(List.of());
            source.setModel(new DefaultComboBoxModel<>(route.toArray(String[]::new)));
            destination.setModel(new DefaultComboBoxModel<>(route.toArray(String[]::new)));
            destination.setSelectedIndex(route.size() - 1);
        });
    }

    private BookingRequest readForm() {
        return new BookingRequest(passenger.getText(), trainNumber.getText(),
                (TravelClass) travelClass.getSelectedItem(), date.getText(),
                (String) source.getSelectedItem(), (String) destination.getSelectedItem());
    }

    private void clear() {
        passenger.setText("");
        trainNumber.setText("");
        date.setText("");
        travelClass.setSelectedIndex(0);
    }

    private String availableTrains() {
        return trains.findAll().stream().map(t -> String.valueOf(t.number()))
                .collect(Collectors.joining(", ", "Available trains: ", ""));
    }
}
