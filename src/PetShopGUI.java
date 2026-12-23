import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Assignment 3: the graphical version of the Pet Shop System.
 * It reuses the Assignment 2 classes and only handles the screen and the events.
 */
public class PetShopGUI extends JFrame {

    private final PetShop shop = new PetShop("Happy Paws Pet Shop");

    // Pets tab
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Type", "Age (mth)", "Price (RM)", "Vaccinated", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JCheckBox onlyAvailable = new JCheckBox("Show available pets only");
    private final JTextArea careArea = area(7);

    // Add Pet tab
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Dog", "Cat", "Fish", "Other"});
    private final JTextField idField = new JTextField(), nameField = new JTextField(),
            ageField = new JTextField(), priceField = new JTextField(),
            breedField = new JTextField(), speciesField = new JTextField();
    private final JCheckBox vaccinatedBox = new JCheckBox("Vaccinated");
    private final JCheckBox trainedBox = new JCheckBox("House trained");
    private final JCheckBox longHairBox = new JCheckBox("Long haired");
    private final JCheckBox indoorBox = new JCheckBox("Indoor only");
    private final JRadioButton freshButton = new JRadioButton("Freshwater", true);
    private final JRadioButton saltButton = new JRadioButton("Saltwater");
    private final JSpinner tankSpinner = new JSpinner(new SpinnerNumberModel(20, 1, 1000, 5));
    private final CardLayout cards = new CardLayout();
    private final JPanel extraPanel = new JPanel(cards);

    // Sell tab and status bar
    private final JComboBox<Customer> customerBox = new JComboBox<>();
    private final JComboBox<Pet> petBox = new JComboBox<>();
    private final JTextArea saleArea = area(12);
    private final JLabel status = new JLabel(" ");

    public PetShopGUI() {
        super("Happy Paws Pet Shop");
        loadSampleData();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Pets", buildPetsTab());
        tabs.addTab("Add Pet", buildAddTab());
        tabs.addTab("Sell a Pet", buildSellTab());

        JLabel title = new JLabel("Happy Paws Pet Shop", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setOpaque(true);
        title.setBackground(new Color(33, 97, 140));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        status.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        add(title, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        refresh();
        setSize(820, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    // ------------------------------------------------------------------ building screens
    private JPanel buildPetsTab() {
        JButton careButton = new JButton("Show Care Card");
        JButton allButton = new JButton("Care Overview");
        careButton.addActionListener(e -> showCareCard());
        allButton.addActionListener(e -> showCareOverview());
        onlyAvailable.addItemListener(e -> refresh());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(22);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(onlyAvailable);
        buttons.add(careButton);
        buttons.add(allButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(new JScrollPane(careArea), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAddTab() {
        ButtonGroup water = new ButtonGroup();
        water.add(freshButton);
        water.add(saltButton);

        extraPanel.add(row(new JLabel("Breed:"), breedField, trainedBox), "Dog");
        extraPanel.add(row(longHairBox, indoorBox), "Cat");
        extraPanel.add(row(freshButton, saltButton, new JLabel("Tank (L):"), tankSpinner), "Fish");
        extraPanel.add(row(new JLabel("Species:"), speciesField), "Other");
        breedField.setColumns(14);
        speciesField.setColumns(14);

        // changing the type swaps the extra fields; fish cannot be vaccinated
        typeBox.addActionListener(e -> {
            String type = (String) typeBox.getSelectedItem();
            cards.show(extraPanel, type);
            vaccinatedBox.setEnabled(!type.equals("Fish"));
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        addField(form, "Pet type:", typeBox);
        addField(form, "Pet ID:", idField);
        addField(form, "Name:", nameField);
        addField(form, "Age in months:", ageField);
        addField(form, "Price (RM):", priceField);
        addField(form, "Health:", vaccinatedBox);

        JButton addButton = new JButton("Add Pet");
        JButton clearButton = new JButton("Clear");
        addButton.addActionListener(e -> addPet());
        clearButton.addActionListener(e -> clearForm());

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        box.add(form);
        box.add(extraPanel);
        box.add(row(addButton, clearButton));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(box, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildSellTab() {
        JButton sellButton = new JButton("Sell Pet");
        JButton reportButton = new JButton("Shop Report");
        sellButton.addActionListener(e -> sellSelectedPet());
        reportButton.addActionListener(e -> showReport());

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(row(new JLabel("Customer:"), customerBox, new JLabel("Pet:"), petBox,
                sellButton, reportButton), BorderLayout.NORTH);
        panel.add(new JScrollPane(saleArea), BorderLayout.CENTER);
        return panel;
    }

    // ------------------------------------------------------------------- event handling
    /** Polymorphism: a Pet reference answers as a Dog, Cat, Fish or plain Pet. */
    private void showCareCard() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            error("Select a pet in the table first.");
            return;
        }
        Pet pet = shop.findPet((String) model.getValueAt(selected, 0));
        careArea.setText(pet.getName() + " the " + pet.getPetType()
                + "\nDetails: " + (pet.getDetails().isEmpty() ? "none" : pet.getDetails())
                + "\nSound: " + pet.makeSound()
                + String.format("%nMonthly care cost: RM %.2f", pet.calculateMonthlyCareCost())
                + "\nCare tip: " + pet.getCareTips()
                + "\nCan be sold now: " + (pet.canBeSold() ? "Yes" : "No"));
        status.setText("Care card shown for " + pet.getName() + ".");
    }

    private void showCareOverview() {
        careArea.setText("");
        for (Pet pet : shop.getPets()) {
            if (!pet.isAvailable()) continue;
            careArea.append(String.format("%s (%s), RM %.2f per month: %s%n", pet.getName(),
                    pet.getPetType(), pet.calculateMonthlyCareCost(), pet.getCareTips()));
        }
        careArea.setCaretPosition(0); // start from the top of the list
        status.setText("Care overview of the pets still in the shop.");
    }

    private void addPet() {
        try {
            String id = idField.getText(), name = nameField.getText();
            int age = Integer.parseInt(ageField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            if (!Double.isFinite(price)) throw new NumberFormatException();
            boolean vaccinated = vaccinatedBox.isSelected();

            Pet pet; // base class reference holding whichever object the user picked
            switch ((String) typeBox.getSelectedItem()) {
                case "Dog":
                    pet = new Dog(id, name, age, price, vaccinated, true,
                            breedField.getText(), trainedBox.isSelected());
                    break;
                case "Cat":
                    pet = new Cat(id, name, age, price, vaccinated, true,
                            longHairBox.isSelected(), indoorBox.isSelected());
                    break;
                case "Fish":
                    pet = new Fish(id, name, age, price, true,
                            saltButton.isSelected(), (Integer) tankSpinner.getValue());
                    break;
                default:
                    pet = new Pet(id, name, speciesField.getText(), age, price, vaccinated, true);
            }

            if (!shop.addPet(pet)) {
                error("Pet ID " + pet.getPetId() + " already exists.");
                return;
            }
            refresh();
            clearForm();
            status.setText(pet.getName() + " added to the shop.");
        } catch (NumberFormatException ex) {
            error("Age must be a whole number and price must be a number.");
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage()); // message comes from the setters
        }
    }

    private void sellSelectedPet() {
        Customer customer = (Customer) customerBox.getSelectedItem();
        Pet pet = (Pet) petBox.getSelectedItem();
        if (pet == null) {
            error("There are no pets left to sell.");
            return;
        }
        String problem = shop.checkSale(customer.getCustomerId(), pet.getPetId());
        if (problem != null) {
            saleArea.append("Sale failed: " + problem + "\n");
            error("Sale failed: " + problem);
            return;
        }
        Sale sale = shop.sellPet(customer.getCustomerId(), pet.getPetId());
        saleArea.append(sale + "\n  " + customer.getName() + " is now " + customer.getMembership()
                + " with " + customer.getLoyaltyPoints() + " points. " + pet.getName()
                + " says " + pet.makeSound() + "\n");
        refresh();
        customerBox.setSelectedItem(customer);
        status.setText("Sale completed.");
    }

    private void showReport() {
        double revenue = 0;
        for (Sale sale : shop.getSales()) revenue += sale.getFinalPrice();
        long inShop = shop.getPets().stream().filter(Pet::isAvailable).count();
        saleArea.append(String.format("--- Report: %d sale(s), revenue RM %.2f, %d of %d pets in shop ---%n",
                shop.getSales().size(), revenue, inShop, shop.getPets().size()));
    }

    // ------------------------------------------------------------------------- helpers
    /** Reloads the table and the drop-down lists from the shop. */
    private void refresh() {
        model.setRowCount(0);
        petBox.removeAllItems();
        for (Pet p : shop.getPets()) {
            if (p.isAvailable()) petBox.addItem(p);
            else if (onlyAvailable.isSelected()) continue;
            model.addRow(new Object[]{p.getPetId(), p.getName(), p.getPetType(), p.getAgeInMonths(),
                    String.format("%.2f", p.getPrice()), p.isVaccinated() ? "Yes" : "No",
                    p.isAvailable() ? "Available" : "Sold"});
        }
        customerBox.removeAllItems();
        for (Customer c : shop.getCustomers()) customerBox.addItem(c);
    }

    private void clearForm() {
        for (JTextField f : new JTextField[]{idField, nameField, ageField, priceField, breedField, speciesField}) {
            f.setText("");
        }
        for (JCheckBox b : new JCheckBox[]{vaccinatedBox, trainedBox, longHairBox, indoorBox}) {
            b.setSelected(false);
        }
        freshButton.setSelected(true);
        tankSpinner.setValue(20);
    }

    private void error(String message) {
        status.setText(message);
        if (isVisible()) {
            JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static JTextArea area(int rows) {
        JTextArea a = new JTextArea(rows, 40);
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return a;
    }

    private static JPanel row(Component... items) {
        JPanel p = new JPanel(new FlowLayout());
        for (Component c : items) p.add(c);
        return p;
    }

    private static void addField(JPanel form, String label, Component field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    /** Same pets and customers as Assignment 2, before any sales. */
    private void loadSampleData() {
        shop.addPet(new Cat("P001", "Mochi", 4, 850, true, true, true, true));
        shop.addPet(new Dog("P002", "Buddy", 10, 1500, true, true, "Labrador", true));
        shop.addPet(new Pet("P003", "Cotton", "Rabbit", 3, 120, false, true));
        shop.addPet(new Fish("P004", "Nemo", 8, 25, true, false, 20));
        shop.addPet(new Pet("P005", "Coco", "Hamster", 5, 45, true, true));
        shop.addPet(new Cat("P006", "Luna", 2, 1100, true, true, true, true));
        shop.addPet(new Dog("P007", "Rex", 5, 900, true, true, "Beagle", false));
        shop.addPet(new Fish("P008", "Coral", 12, 180, true, true, 100));
        shop.registerCustomer(new Customer("C001", "Aiman", "012-3456789", "Standard", 90, 900, true));
        shop.registerCustomer(new Customer("C002", "Sofea", "019-8765432", "Gold", 320, 3200, true));
        shop.registerCustomer(new Customer("C003", "Hakim", "013-5557788", "Standard", 0, 0, true));
        shop.registerCustomer(new Customer("C004", "Lina", "017-1112233", "Standard", 0, 0, false));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PetShopGUI().setVisible(true));
    }
}
