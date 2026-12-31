package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.booking.BookingRequest;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.backend.booking.TravelClass;
import com.oibsip.reservation.backend.shared.ValidationException;
import com.oibsip.reservation.backend.trains.Train;
import com.oibsip.reservation.backend.trains.TrainRepository;
import com.oibsip.reservation.frontend.shared.Card;
import com.oibsip.reservation.frontend.shared.ErrorLabel;
import com.oibsip.reservation.frontend.shared.Form;
import com.oibsip.reservation.frontend.shared.Page;
import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** First step of a booking: choose the journey, then one of the trains that make it. */
public class SearchPage extends Page {
    private final TrainRepository trains;
    private final BookingService bookings;
    private final Consumer<BookingRequest> onChoose;
    private final JComboBox<String> from;
    private final JComboBox<String> to;
    private final JTextField date = new JTextField();
    private final JComboBox<TravelClass> travelClass = new JComboBox<>(TravelClass.values());
    private final ErrorLabel message = new ErrorLabel();
    private final JPanel results = new JPanel(new GridBagLayout());

    public SearchPage(TrainRepository trains, BookingService bookings, Consumer<BookingRequest> onChoose) {
        super("Book train tickets");
        this.trains = trains;
        this.bookings = bookings;
        this.onChoose = onChoose;
        String[] stations = trains.stations().toArray(String[]::new);
        from = new JComboBox<>(stations);
        to = new JComboBox<>(stations);
        from.setSelectedItem("Visakhapatnam");
        to.setSelectedItem("Hyderabad");
        date.putClientProperty("JTextField.placeholderText", "DD-MM-YYYY");
        setDay(1);

        addRow(searchCard(), 18);
        results.setOpaque(false);
        addRow(results, 0);
    }

    private Card searchCard() {
        JButton swap = new JButton("Swap");
        swap.getAccessibleContext().setAccessibleName("Swap stations");
        swap.addActionListener(event -> {
            Object start = from.getSelectedItem();
            from.setSelectedItem(to.getSelectedItem());
            to.setSelectedItem(start);
        });
        JButton search = new JButton("Search trains");
        search.addActionListener(event -> message.attempt(this::search));
        setDefaultButton(search);
        JButton byNumber = new JButton("Book by train number");
        byNumber.addActionListener(event -> onChoose.accept(request("", null, null)));

        Card card = new Card(new GridBagLayout());
        place(card, Form.labelled("From", from), 0, 0);
        card.add(swap, new GridBagConstraints(1, 0, 1, 1, 0, 0, GridBagConstraints.SOUTH,
                GridBagConstraints.NONE, new Insets(0, 10, 14, 10), 0, 0));
        place(card, Form.labelled("To", to), 2, 0);
        place(card, Form.labelled("Date of journey", dateRow()), 0, 1);
        place(card, Form.labelled("Class", travelClass), 2, 1);
        card.add(message, new GridBagConstraints(0, 2, 3, 1, 1, 0, GridBagConstraints.LINE_START,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 8, 0), 0, 0));
        JPanel actions = row();
        actions.add(search);
        actions.add(byNumber);
        card.add(actions, new GridBagConstraints(0, 3, 3, 1, 1, 0, GridBagConstraints.LINE_START,
                GridBagConstraints.HORIZONTAL, new Insets(0, -10, 0, 0), 0, 0));
        return card;
    }

    private JPanel dateRow() {
        JButton today = new JButton("Today");
        today.addActionListener(event -> setDay(0));
        JButton tomorrow = new JButton("Tomorrow");
        tomorrow.addActionListener(event -> setDay(1));
        // Narrow buttons leave the whole date visible in the smallest window.
        today.setMargin(new Insets(8, 8, 8, 8));
        tomorrow.setMargin(new Insets(8, 8, 8, 8));
        JPanel quick = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quick.setOpaque(false);
        quick.add(today);
        quick.add(tomorrow);
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(date);
        row.add(quick, BorderLayout.EAST);
        return row;
    }

    private void setDay(int daysFromToday) {
        date.setText(bookings.today().plusDays(daysFromToday).format(BookingService.DATE));
    }

    private void search() {
        results.removeAll();
        String start = (String) from.getSelectedItem();
        String end = (String) to.getSelectedItem();
        try {
            bookings.parseDate(date.getText());
            if (start.equals(end)) throw new ValidationException("Choose two different stations.");
            List<Train> found = trains.findBetween(start, end);
            if (found.isEmpty()) {
                throw new ValidationException("No direct train goes from " + start + " to " + end + ".");
            }
            addResult(Theme.label(found.size() + (found.size() == 1 ? " train" : " trains") + " from " + start
                    + " to " + end + " on " + date.getText().strip(), Theme.bold(17), Color.WHITE));
            for (Train train : found) addResult(trainCard(train, start, end));
        } finally {
            results.revalidate();
            results.repaint();
        }
    }

    private Card trainCard(Train train, String start, String end) {
        int first = train.route().indexOf(start);
        int last = train.route().indexOf(end);
        List<String> between = train.route().subList(first + 1, last);
        JPanel text = new JPanel(new GridLayout(0, 1, 0, 4));
        text.setOpaque(false);
        text.add(Theme.label(train.number() + "  " + train.name(), Theme.bold(18), Theme.INK));
        text.add(Theme.label(start + "  →  " + end, Theme.bold(15), Theme.NAVY));
        text.add(Theme.label(between.isEmpty() ? "No stops in between" : "Via " + String.join(", ", between),
                Theme.plain(14), Theme.MUTED));

        JButton book = Theme.primary("Book now");
        book.getAccessibleContext().setAccessibleName("Book " + train.name());
        book.addActionListener(event -> onChoose.accept(request(String.valueOf(train.number()), start, end)));
        JPanel side = new JPanel(new GridBagLayout());
        side.setOpaque(false);
        side.add(book);

        Card card = new Card(new BorderLayout(20, 0));
        card.add(text);
        card.add(side, BorderLayout.EAST);
        return card;
    }

    private BookingRequest request(String trainNumber, String start, String end) {
        return new BookingRequest("", trainNumber, (TravelClass) travelClass.getSelectedItem(), date.getText(), start, end);
    }

    private void addResult(JComponent component) {
        results.add(component, new GridBagConstraints(0, GridBagConstraints.RELATIVE, 1, 1, 1, 0,
                GridBagConstraints.LINE_START, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 12, 0), 0, 0));
    }

    private static void place(Card card, JPanel field, int column, int row) {
        // The same preferred width, so both columns share the space equally.
        field.setPreferredSize(new Dimension(300, field.getPreferredSize().height));
        card.add(field, new GridBagConstraints(column, row, 1, 1, 1, 0, GridBagConstraints.LINE_START,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 14, 0), 0, 0));
    }

    private static JPanel row() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        return row;
    }
}
