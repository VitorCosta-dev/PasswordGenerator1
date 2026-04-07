import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.security.SecureRandom;

public class PasswordGenerator extends JFrame {

    private static final Color BG_PRIMARY   = new Color(28,  28,  32);
    private static final Color BG_SECONDARY = new Color(38,  38,  44);
    private static final Color BG_CARD      = new Color(44,  44,  52);
    private static final Color ACCENT       = new Color(127, 119, 221);
    private static final Color ACCENT_LIGHT = new Color(174, 169, 236);
    private static final Color TEXT_PRIMARY = new Color(230, 230, 240);
    private static final Color TEXT_MUTED   = new Color(140, 138, 160);
    private static final Color BORDER_COLOR = new Color(60,  60,  72);

    private static final String UPPER    = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER    = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS   = "0123456789";
    private static final String SYMBOLS  = "!@#$%^&*()-_=+[]{}|;:,.<>?";
    private static final String AMBIGUOUS = "O0Il1";

    private final SecureRandom random = new SecureRandom();

    private JSlider lengthSlider;
    private JLabel lengthLabel;
    private JCheckBox cbUpper, cbLower, cbDigits, cbSymbols, cbNoAmb;
    private JTextField passwordField;
    private JLabel strengthLabel;
    private JProgressBar strengthBar;
    private DefaultListModel<String> historyModel;
    private JList<String> historyList;
    private JButton btnCopy;

    public PasswordGenerator() {
        setTitle("Gerador de Senhas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 680);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BG_PRIMARY);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(BG_PRIMARY);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Gerador de Senhas");
        title.setFont(new Font("SansSerif", Font.PLAIN, 20));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);
        root.add(title);
        root.add(Box.createVerticalStrut(16));

        root.add(buildLengthCard());
        root.add(Box.createVerticalStrut(10));
        root.add(buildOptionsCard());
        root.add(Box.createVerticalStrut(10));
        root.add(buildOutputCard());
        root.add(Box.createVerticalStrut(10));
        root.add(buildHistoryCard());

        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_PRIMARY);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll);

        generatePassword();
        setVisible(true);
    }

    private JPanel buildLengthCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(12, 0));
        card.add(sectionTitle("Comprimento"), BorderLayout.NORTH);

        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(BG_CARD);
        row.setBorder(new EmptyBorder(8, 0, 0, 0));

        lengthSlider = new JSlider(6, 64, 16);
        lengthSlider.setBackground(BG_CARD);
        lengthSlider.setForeground(ACCENT);
        lengthSlider.addChangeListener(e -> {
            lengthLabel.setText(String.valueOf(lengthSlider.getValue()));
            generatePassword();
        });

        lengthLabel = new JLabel("16");
        lengthLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lengthLabel.setForeground(TEXT_PRIMARY);
        lengthLabel.setPreferredSize(new Dimension(32, 20));
        lengthLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(lengthSlider, BorderLayout.CENTER);
        row.add(lengthLabel, BorderLayout.EAST);
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildOptionsCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout());
        card.add(sectionTitle("Tipos de caracteres"), BorderLayout.NORTH);

        JPanel opts = new JPanel();
        opts.setLayout(new BoxLayout(opts, BoxLayout.Y_AXIS));
        opts.setBackground(BG_CARD);
        opts.setBorder(new EmptyBorder(8, 0, 0, 0));

        cbUpper   = createCheckBox("Maiúsculas (A–Z)", true);
        cbLower   = createCheckBox("Minúsculas (a–z)", true);
        cbDigits  = createCheckBox("Números (0–9)", true);
        cbSymbols = createCheckBox("Símbolos (!@#$%^&*)", false);
        cbNoAmb   = createCheckBox("Excluir ambíguos (0, O, l, I)", false);

        opts.add(cbUpper);
        opts.add(Box.createVerticalStrut(6));
        opts.add(cbLower);
        opts.add(Box.createVerticalStrut(6));
        opts.add(cbDigits);
        opts.add(Box.createVerticalStrut(6));
        opts.add(cbSymbols);
        opts.add(Box.createVerticalStrut(6));
        opts.add(cbNoAmb);

        card.add(opts, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildOutputCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(sectionTitle("Senha gerada"), BorderLayout.NORTH);

        passwordField = new JTextField();
        passwordField.setFont(new Font("Monospaced", Font.PLAIN, 15));
        passwordField.setBackground(BG_SECONDARY);
        passwordField.setForeground(TEXT_PRIMARY);
        passwordField.setCaretColor(TEXT_PRIMARY);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(10, 12, 10, 12)
        ));
        passwordField.setEditable(false);
        card.add(passwordField, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(10, 6));
        bottom.setBackground(BG_CARD);

        JPanel strengthPanel = new JPanel(new BorderLayout(8, 4));
        strengthPanel.setBackground(BG_CARD);

        strengthLabel = new JLabel("—");
        strengthLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        strengthLabel.setForeground(TEXT_MUTED);

        strengthBar = new JProgressBar(0, 6);
        strengthBar.setPreferredSize(new Dimension(0, 5));
        strengthBar.setBorderPainted(false);
        strengthBar.setBackground(BORDER_COLOR);
        strengthBar.setForeground(ACCENT);

        strengthPanel.add(strengthLabel, BorderLayout.NORTH);
        strengthPanel.add(strengthBar, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        buttons.setBackground(BG_CARD);

        JButton btnNew = createButton("Nova senha", false);
        btnCopy = createButton("Copiar", true);

        btnNew.addActionListener(e -> generatePassword());
        btnCopy.addActionListener(e -> copyToClipboard());

        buttons.add(btnNew);
        buttons.add(btnCopy);

        bottom.add(strengthPanel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildHistoryCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 8));
        card.add(sectionTitle("Histórico"), BorderLayout.NORTH);

        historyModel = new DefaultListModel<>();
        historyList = new JList<>(historyModel);
        historyList.setBackground(BG_SECONDARY);
        historyList.setForeground(TEXT_PRIMARY);
        historyList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        historyList.setFixedCellHeight(32);
        historyList.setBorder(new EmptyBorder(4, 8, 4, 8));
        historyList.setCellRenderer(new HistoryCellRenderer());

        JScrollPane sp = new JScrollPane(historyList);
        sp.setPreferredSize(new Dimension(0, 140));
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        sp.getViewport().setBackground(BG_SECONDARY);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private void generatePassword() {
        String charset = buildCharset();
        if (charset.isEmpty()) {
            passwordField.setText("Selecione ao menos um tipo");
            strengthLabel.setText("—");
            strengthBar.setValue(0);
            return;
        }
        int len = lengthSlider.getValue();
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(charset.charAt(random.nextInt(charset.length())));
        }
        String password = sb.toString();
        passwordField.setText(password);
        updateStrength(password);
        addToHistory(password);
    }

    private String buildCharset() {
        StringBuilder sb = new StringBuilder();
        if (cbUpper.isSelected())   sb.append(UPPER);
        if (cbLower.isSelected())   sb.append(LOWER);
        if (cbDigits.isSelected())  sb.append(DIGITS);
        if (cbSymbols.isSelected()) sb.append(SYMBOLS);
        if (cbNoAmb.isSelected()) {
            String filtered = sb.toString();
            sb.setLength(0);
            for (char c : filtered.toCharArray()) {
                if (AMBIGUOUS.indexOf(c) == -1) sb.append(c);
            }
        }
        return sb.toString();
    }

    private void updateStrength(String p) {
        int score = 0;
        if (p.length() >= 8)               score++;
        if (p.length() >= 16)              score++;
        if (p.matches(".*[A-Z].*"))        score++;
        if (p.matches(".*[a-z].*"))        score++;
        if (p.matches(".*[0-9].*"))        score++;
        if (p.matches(".*[^A-Za-z0-9].*")) score++;

        String[] labels = {"", "Fraca", "Razoável", "Razoável", "Boa", "Forte", "Excelente"};
        Color[] colors = {
                BORDER_COLOR,
                new Color(226, 75, 74),
                new Color(239, 159, 39),
                new Color(239, 159, 39),
                new Color(29, 158, 117),
                new Color(15, 110, 86),
                ACCENT
        };

        strengthLabel.setText(score > 0 ? labels[score] : "—");
        strengthLabel.setForeground(score > 0 ? colors[score] : TEXT_MUTED);
        strengthBar.setValue(score);
        strengthBar.setForeground(colors[score]);
    }

    private void addToHistory(String password) {
        historyModel.add(0, password);
        if (historyModel.size() > 5) historyModel.remove(historyModel.size() - 1);
    }

    private void copyToClipboard() {
        String text = passwordField.getText();
        if (text.isEmpty()) return;
        Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(new StringSelection(text), null);
        String original = btnCopy.getText();
        btnCopy.setText("Copiado!");
        Timer t = new Timer(1500, e -> btnCopy.setText(original));
        t.setRepeats(false);
        t.start();
    }

    private JPanel createCard() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(14, 16, 14, 16)
        ));
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return p;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JCheckBox createCheckBox(String text, boolean selected) {
        JCheckBox cb = new JCheckBox(text, selected);
        cb.setBackground(BG_CARD);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setFocusPainted(false);
        cb.addActionListener(e -> generatePassword());
        return cb;
    }

    private JButton createButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (primary) {
            btn.setBackground(new Color(60, 52, 137));
            btn.setForeground(ACCENT_LIGHT);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT),
                    new EmptyBorder(7, 12, 7, 12)
            ));
        } else {
            btn.setBackground(BG_SECONDARY);
            btn.setForeground(TEXT_PRIMARY);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR),
                    new EmptyBorder(7, 12, 7, 12)
            ));
        }
        return btn;
    }

    private class HistoryCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
            label.setBackground(isSelected ? BG_CARD : BG_SECONDARY);
            label.setForeground(isSelected ? ACCENT_LIGHT : TEXT_PRIMARY);
            label.setFont(new Font("Monospaced", Font.PLAIN, 12));
            label.setBorder(new EmptyBorder(4, 8, 4, 8));
            return label;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PasswordGenerator::new);
    }
}