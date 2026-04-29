import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CodeHonorGUI extends JFrame {

    //Colour Palette (We are using dark theme)
    private static final Color BG        = new Color(10,  12,  20);
    private static final Color CARD      = new Color(20,  23,  38);
    private static final Color CARD2     = new Color(26,  30,  48);
    private static final Color SURFACE   = new Color(30,  34,  54);
    private static final Color BORDER    = new Color(45,  50,  80);
    private static final Color BORDER2   = new Color(60,  66, 100);

    // Accent palette
    private static final Color INDIGO    = new Color(99,  102, 241);
    private static final Color INDIGO_DIM= new Color(60,   63, 160);
    private static final Color PURPLE    = new Color(168,  85, 247);
    private static final Color CYAN      = new Color(34,  211, 238);
    private static final Color GREEN     = new Color(52,  211, 153);
    private static final Color RED       = new Color(248,  113, 113);
    private static final Color YELLOW    = new Color(251, 191,  36);

    // Text colors
    private static final Color TEXT      = new Color(236, 240, 255);
    private static final Color TEXT_SEC  = new Color(160, 170, 200);
    private static final Color DIM       = new Color(90,  100, 140);
    private static final Color DIM2      = new Color(60,   68, 100);

    private final ArrayList<FileEntry>        files   = new ArrayList<>();
    private final ArrayList<ComparisonResult> results = new ArrayList<>();
    private ComparisonResult                  current = null;

    private JPanel     cardPanel;
    private CardLayout cards;

    private DefaultListModel<String> fileListModel;
    private JList<String>            fileList;
    private JLabel                   fileCountLabel;

    private JPanel matrixPanel;
    private JPanel rankPanel;

    private JLabel    detailTitle;
    private JLabel    lcsVal, jaccardVal, avgVal, verdictVal;
    private JTextArea codeAreaA, codeAreaB, suspiciousArea, aiArea;
    private JButton   runAiBtn;

    public CodeHonorGUI() {
        setTitle("CodeHonor : Plagiarism Detector");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 840);
        setMinimumSize(new Dimension(1050, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        add(buildHeader(), BorderLayout.NORTH);

        cards     = new CardLayout();
        cardPanel = new JPanel(cards);
        cardPanel.setBackground(BG);
        cardPanel.add(buildUploadScreen(), "UPLOAD");
        cardPanel.add(buildMatrixScreen(), "MATRIX");
        cardPanel.add(buildDetailScreen(), "DETAIL");
        add(cardPanel, BorderLayout.CENTER);

        cards.show(cardPanel, "UPLOAD");
        setVisible(true);
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(22, 24, 42), getWidth(), 0, new Color(16, 18, 32));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDER);
                g2.fillRect(0, getHeight()-1, getWidth(), 1);
                g2.setColor(new Color(99, 102, 241, 100));
                g2.fillRect(getWidth()/3, getHeight()-1, getWidth()/3, 1);
                g2.dispose();
            }
        };
        h.setOpaque(false);
        h.setPreferredSize(new Dimension(0, 58));

        // Left panel
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.setBorder(eb(0, 20, 0, 0));

        JLabel title = lbl("CodeHonor", 20, TEXT, true);
        title.setBorder(eb(0, 12, 0, 0));

        JLabel dot = lbl("  ·  ", 14, DIM, false);
        JLabel sub  = lbl("Plagiarism Detector", 13, TEXT_SEC, false);

        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleGroup.setOpaque(false);
        titleGroup.setBorder(eb(0, 4, 0, 0));
        titleGroup.add(title);
        titleGroup.add(dot);
        titleGroup.add(sub);
        left.add(titleGroup);

        JPanel leftWrap  = new JPanel(new GridBagLayout());  leftWrap.setOpaque(false);  leftWrap.add(left);
        h.add(leftWrap,  BorderLayout.WEST);
        return h;
    }

    private JPanel buildUploadScreen() {
        JPanel root = new JPanel(new BorderLayout(20, 16));
        root.setBackground(BG);
        root.setBorder(eb(28, 36, 24, 36));

        // Page title 2nd line
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setBackground(BG);
        titleRow.setBorder(eb(0, 0, 16, 0));
        titleRow.add(lbl("Load Assignment Files", 24, TEXT, true));
        JLabel desc = lbl(" Upload coding assignment files to compare (Maximum 10)", 13, DIM, false);
        desc.setBorder(eb(6, 0, 0, 0));
        titleRow.add(desc);
        root.add(titleRow, BorderLayout.NORTH);

        // ── File listing in assignmnet file box
        JPanel listCard = surfaceCard();
        listCard.setLayout(new BorderLayout(0, 14));

        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setBackground(CARD);
        listHeader.setBorder(eb(0, 0, 8, 0));
        JPanel lhLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        lhLeft.setBackground(CARD);
        lhLeft.add(lbl("Source Files", 14, TEXT, true));
        fileCountLabel = pill("0 / 10", DIM, SURFACE);
        listHeader.add(lhLeft, BorderLayout.WEST);
        listHeader.add(fileCountLabel, BorderLayout.EAST);

        fileListModel = new DefaultListModel<>();
        fileList = new JList<>(fileListModel);
        fileList.setBackground(SURFACE);
        fileList.setForeground(TEXT_SEC);
        fileList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        fileList.setSelectionBackground(INDIGO_DIM);
        fileList.setSelectionForeground(TEXT);
        fileList.setFixedCellHeight(40);
        fileList.setBorder(eb(4, 4, 4, 4));
        fileList.setCellRenderer(new FileListRenderer());

        JPanel listWrapper = new JPanel(new BorderLayout());
        listWrapper.setBackground(SURFACE);
        listWrapper.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        listWrapper.add(scroll(fileList), BorderLayout.CENTER);

        // File handling Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(CARD);
        btnRow.setBorder(eb(10, 0, 0, 0));
        JButton addBtn    = btn("Add Files",  INDIGO);
        JButton removeBtn = btn(" Remove ",      SURFACE);
        JButton clearBtn  = btn(" Clear All ",   SURFACE);
        JButton runBtn    = accentBtn(" Do Analysis ", GREEN, new Color(5, 46, 22));
        addBtn.addActionListener(e    -> addFiles());
        removeBtn.addActionListener(e -> removeSelected());
        clearBtn.addActionListener(e  -> clearFiles());
        runBtn.addActionListener(e    -> runAnalysis());
        btnRow.add(addBtn); btnRow.add(removeBtn); btnRow.add(clearBtn);
        btnRow.add(Box.createHorizontalStrut(12)); btnRow.add(runBtn);

        listCard.add(listHeader,   BorderLayout.NORTH);
        listCard.add(listWrapper,  BorderLayout.CENTER);
        listCard.add(btnRow,       BorderLayout.SOUTH);

        // Right side 3 boxes Sidebar on main screen
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG);

        // Steps box
        JPanel howCard = surfaceCard();
        howCard.setLayout(new BoxLayout(howCard, BoxLayout.Y_AXIS));
        howCard.setAlignmentX(LEFT_ALIGNMENT);
        JPanel howTitleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        howTitleRow.setBackground(CARD);
        howTitleRow.setAlignmentX(LEFT_ALIGNMENT);
        howTitleRow.add(lbl(" How it works : ", 14, TEXT, true));
        howCard.add(howTitleRow);
        howCard.add(Box.createVerticalStrut(12));
        String[] steps = {"1. Upload coding assignment files.", "2. Click on Do Analysis button.",
            "3. Observe the Similarity Matrix.", "4. Click any cell for detailed analysis.",
            "5. Click on Ask AI button for depth analysis using Groq."};
        for (String s : steps) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
            row.setBackground(CARD);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.add(lbl(s, 12, TEXT_SEC, false));
            howCard.add(row);
        }

        // Verdiction box on main page
        JPanel vCard = surfaceCard();
        vCard.setLayout(new BoxLayout(vCard, BoxLayout.Y_AXIS));
        vCard.setAlignmentX(LEFT_ALIGNMENT);
        JPanel vTitleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        vTitleRow.setBackground(CARD);
        vTitleRow.setAlignmentX(LEFT_ALIGNMENT);
        vTitleRow.add(lbl(" Verdiction Thresholds ", 14, TEXT, true));
        vCard.add(vTitleRow);
        vCard.add(Box.createVerticalStrut(13));
        Object[][] tv = {{" ≥70% "," PLAGIARISED ",RED,new Color(80,10,10)},
                         {" 40–69% "," SUSPICIOUS ",YELLOW,new Color(70,50,0)},
                         {" <40% "," ORIGINAL ",GREEN,new Color(0,60,35)}};
        for (Object[] t : tv) 
        {
            vCard.add(thresholdRow((String)t[0],(String)t[1],(Color)t[2],(Color)t[3]));
            vCard.add(Box.createVerticalStrut(8));
        }

        // AI information box 
        JPanel aiCard = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0,new Color(35,18,58),getWidth(),getHeight(),new Color(22,18,48));
                g2.setPaint(gp); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                g2.setColor(new Color(168,85,247,65)); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12); g2.dispose();
            }
        };
        aiCard.setLayout(new BoxLayout(aiCard, BoxLayout.Y_AXIS));
        aiCard.setOpaque(false);
        aiCard.setBorder(eb(14, 14, 14, 14));
        aiCard.setAlignmentX(LEFT_ALIGNMENT);
        JPanel aiTitleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        aiTitleRow.setOpaque(false); aiTitleRow.setAlignmentX(LEFT_ALIGNMENT);
        aiTitleRow.add(lbl(" Powered by Groq AI ", 14, PURPLE, true));
        aiCard.add(aiTitleRow); aiCard.add(Box.createVerticalStrut(10));
        for (String[] row : new String[][]{
            {"Model used ","llama-3.3-70b-versatile"},{"Limit ","30 req/min"}}) 
        {
            JPanel r = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 1));
            r.setOpaque(false); r.setAlignmentX(LEFT_ALIGNMENT);
            r.add(lbl(row[0] + ":  ", 13, DIM, true));
            r.add(lbl(row[1], 13, row[0].equals("Key") ? GREEN : TEXT_SEC, false));
            aiCard.add(r);
        }

        sidebar.add(howCard); sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(vCard);   sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(aiCard);  sidebar.add(Box.createVerticalGlue());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listCard, sidebar);
        split.setResizeWeight(0.70); split.setDividerSize(10);
        split.setBackground(BG); split.setBorder(null);
        styleDivider(split);
        root.add(split, BorderLayout.CENTER);
        return root;
    }

    // Main screen structure ends here.
    //Screen 2 starts here (matrix + ranking)

    private JPanel buildMatrixScreen() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(BG);
        root.setBorder(eb(24, 32, 24, 32));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(BG);
        toolbar.setBorder(eb(0, 0, 16, 0));
        JButton backBtn = navBtn(" Back ");
        backBtn.addActionListener(e -> cards.show(cardPanel, "UPLOAD"));
        JPanel titleArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleArea.setBackground(BG);
        titleArea.setBorder(eb(0, 16, 0, 0));
        titleArea.add(lbl(" Analysis Results", 22, TEXT, true));
        JLabel hint = lbl(" Click any cell for depth analysis of a pair ", 12, DIM, false);
        hint.setBorder(eb(6, 0, 0, 0));
        titleArea.add(hint);
        toolbar.add(backBtn,   BorderLayout.WEST);
        toolbar.add(titleArea, BorderLayout.CENTER);
        root.add(toolbar, BorderLayout.NORTH);

        matrixPanel = new JPanel(new BorderLayout());
        matrixPanel.setBackground(CARD);
        matrixPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true), eb(14,14,14,14)));

        rankPanel = new JPanel(new BorderLayout());
        rankPanel.setBackground(CARD);
        rankPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true), eb(14,14,14,14)));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, matrixPanel, rankPanel);
        split.setResizeWeight(0.62); split.setDividerSize(10);
        split.setBackground(BG); split.setBorder(null);
        styleDivider(split);
        root.add(split, BorderLayout.CENTER);
        return root;
    }

    // Screen 2 ends here
    // Screen 3 starts (detailed view)
    private JPanel buildDetailScreen() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG);
        root.setBorder(eb(18, 28, 14, 28));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(BG);
        toolbar.setBorder(eb(0, 0, 10, 0));
        JButton backBtn = navBtn(" Back ");
        backBtn.addActionListener(e -> cards.show(cardPanel, "MATRIX"));
        detailTitle = lbl("Select a pair to inspect", 16, TEXT_SEC, false);
        detailTitle.setBorder(eb(0, 16, 0, 0));
        toolbar.add(backBtn,     BorderLayout.WEST);
        toolbar.add(detailTitle, BorderLayout.CENTER);
        root.add(toolbar, BorderLayout.NORTH);

        // Score boxes
        JPanel scoresRow = new JPanel(new GridLayout(1, 4, 10, 0));
        scoresRow.setBackground(BG);
        scoresRow.setBorder(eb(0, 0, 10, 0));
        lcsVal     = new JLabel("—", SwingConstants.CENTER);
        jaccardVal = new JLabel("—", SwingConstants.CENTER);
        avgVal     = new JLabel("—", SwingConstants.CENTER);
        verdictVal = new JLabel("—", SwingConstants.CENTER);
        scoresRow.add(buildScoreBox(lcsVal,     " LCS Score ",    INDIGO));
        scoresRow.add(buildScoreBox(jaccardVal, " Jaccard Score ", PURPLE));
        scoresRow.add(buildScoreBox(avgVal,     " Average Score ", CYAN));
        scoresRow.add(buildScoreBox(verdictVal, " Verdiction ",       DIM));

        // Code boxes
        codeAreaA = codeArea();
        codeAreaB = codeArea();
        JSplitPane editorSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            editorPanel(" File A ", codeAreaA, INDIGO),
            editorPanel(" File B ", codeAreaB, PURPLE));
        editorSplit.setResizeWeight(0.5); editorSplit.setDividerSize(8);
        editorSplit.setBorder(null); styleDivider(editorSplit);

        // Bottom panels
        suspiciousArea = textArea();
        aiArea         = textArea();

        runAiBtn = accentBtn(" Ask AI — Who Copied? ", PURPLE, TEXT);
        runAiBtn.addActionListener(e -> runAIAnalysis());

        JPanel suspCard = surfaceCard();
        suspCard.setLayout(new BorderLayout(0, 10));
        JPanel suspHdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        suspHdr.setBackground(CARD);
        suspHdr.add(lbl(" Suspicious Sections ", 13, TEXT, true));
        suspCard.add(suspHdr, BorderLayout.NORTH);
        suspCard.add(scroll(suspiciousArea), BorderLayout.CENTER);

        JPanel aiCard2 = surfaceCard();
        aiCard2.setLayout(new BorderLayout(0, 10));
        JPanel aiHdr = new JPanel(new BorderLayout());
        aiHdr.setBackground(CARD);
        JPanel aiHdrLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        aiHdrLeft.setBackground(CARD);
        aiHdrLeft.add(lbl(" AI Analysis ", 13, TEXT, true));
        aiHdr.add(aiHdrLeft, BorderLayout.WEST);
        aiHdr.add(runAiBtn, BorderLayout.EAST);
        aiCard2.add(aiHdr, BorderLayout.NORTH);
        aiCard2.add(scroll(aiArea), BorderLayout.CENTER);

        JSplitPane bottomSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, suspCard, aiCard2);
        bottomSplit.setResizeWeight(0.42); bottomSplit.setDividerSize(8);
        bottomSplit.setBorder(null); bottomSplit.setPreferredSize(new Dimension(0, 200));
        styleDivider(bottomSplit);

        JPanel stack = new JPanel(new BorderLayout(0, 8));
        stack.setBackground(BG);
        stack.add(scoresRow,   BorderLayout.NORTH);
        stack.add(editorSplit, BorderLayout.CENTER);
        stack.add(bottomSplit, BorderLayout.SOUTH);
        root.add(stack, BorderLayout.CENTER);
        return root;
    }

    // GUI designing ends here
    //--------------------------------------------------------LOGIC--------------------------------------------------------------
    // LOGIC for file management
    private void addFiles() {
        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(true);
        fc.setDialogTitle("Select coding assignment files (Maximum 10 files)");
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        for (File f : fc.getSelectedFiles()) {
            if (files.size() >= 10) {
                JOptionPane.showMessageDialog(this, " Maximum 10 files allowed ", "Limit reached", JOptionPane.WARNING_MESSAGE);
                break;
            }
            try {
                String code = new String(Files.readAllBytes(f.toPath()));
                files.add(new FileEntry(f.getName(), code, f.lastModified()));
                fileListModel.addElement(f.getName() + "\t" + f.length());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Cannot read: " + f.getName(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        updateFileCount();
    }

    private void removeSelected() {
        int idx = fileList.getSelectedIndex();
        if (idx < 0) return;
        files.remove(idx); fileListModel.remove(idx);
        updateFileCount();
    }

    private void clearFiles() {
        files.clear(); results.clear(); fileListModel.clear();
        updateFileCount();
    }

    private void updateFileCount() {
        int n = files.size();
        fileCountLabel.setText("  " + n + " / 10  ");
        fileCountLabel.setForeground(n >= 10 ? RED : DIM);
        fileCountLabel.setBackground(n >= 10 ? new Color(80, 20, 20) : SURFACE);
    }

    // LOGIC for run analysis
    private void runAnalysis() {
        if (files.size() < 2) {
            JOptionPane.showMessageDialog(this, "Upload at least 2 files", "Not enough files!!", JOptionPane.WARNING_MESSAGE);
            return;
        }
        results.clear();
        for (int i = 0; i < files.size(); i++)
            for (int j = i + 1; j < files.size(); j++)
                results.add(new ComparisonResult(files.get(i), files.get(j)));
        rebuildMatrix();
        rebuildRanking();
        cards.show(cardPanel, "MATRIX");
    }

    // LOGIC for similarity matrix
    private void rebuildMatrix() {
        matrixPanel.removeAll();
        int n = files.size();
        String[] names = files.stream().map(f -> shortenName(f.fileName)).toArray(String[]::new);
        String[] cols = new String[n + 1]; cols[0] = "";
        System.arraycopy(names, 0, cols, 1, n);
        Object[][] data = new Object[n][n + 1];
        for (int i = 0; i < n; i++) {
            data[i][0] = names[i];
            for (int j = 0; j < n; j++) {
                if (i == j) { data[i][j+1] = "—"; continue; }
                ComparisonResult r = findResult(i, j);
                data[i][j+1] = r != null ? r.shortLabel() : "—";
            }
        }
        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setBackground(SURFACE); table.setForeground(TEXT);
        table.setGridColor(new Color(35, 40, 65)); table.setRowHeight(44);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setSelectionBackground(INDIGO_DIM); table.setSelectionForeground(TEXT);

        JTableHeader th = table.getTableHeader();
        th.setBackground(new Color(18, 21, 36)); th.setForeground(DIM);
        th.setFont(new Font("Segoe UI", Font.BOLD, 12)); th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(0, 36));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBackground(SURFACE); setForeground(TEXT_SEC);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(35, 40, 65)));
                String s = val == null ? "" : val.toString();
                if (col == 0) {
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setBorder(new EmptyBorder(0, 12, 0, 8));
                    setForeground(DIM); setFont(new Font("Segoe UI", Font.BOLD, 12));
                    setBackground(new Color(18, 21, 36)); return this;
                }
                if (s.equals("—")) { setForeground(DIM2); return this; }
                if (s.endsWith("%")) {
                    double v = Double.parseDouble(s.replace("%", ""));
                    if      (v >= 70) { setBackground(new Color(90,15,15)); setForeground(new Color(255,180,180)); }
                    else if (v >= 40) { setBackground(new Color(90,58,5));  setForeground(new Color(255,230,160)); }
                    else              { setBackground(new Color(5,60,40));  setForeground(new Color(150,255,200)); }
                }
                if (sel) { setBackground(INDIGO_DIM); setForeground(TEXT); }
                return this;
            }
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint()), col = table.columnAtPoint(e.getPoint());
                if (col < 1 || row == col - 1) return;
                ComparisonResult r = findResult(row, col - 1);
                if (r != null) openDetail(r);
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        sp.getViewport().setBackground(SURFACE);

        matrixPanel.add(sectionHeader(" Similarity Matrix "," "), BorderLayout.NORTH);
        matrixPanel.add(sp, BorderLayout.CENTER);
        matrixPanel.revalidate(); matrixPanel.repaint();
    }

    // LOGIC for ranking list
    private void rebuildRanking() {
        rankPanel.removeAll();
        ArrayList<ComparisonResult> sorted = new ArrayList<>(results);
        sorted.sort((a, b) -> Double.compare(b.avgScore, a.avgScore));
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(SURFACE);
        list.setBorder(eb(4, 0, 4, 0));
        for (int i = 0; i < sorted.size(); i++) list.add(rankRow(i + 1, sorted.get(i)));
        rankPanel.add(sectionHeader(" Ranking by Suspiciousness ", " "), BorderLayout.NORTH);
        rankPanel.add(scroll(list), BorderLayout.CENTER);
        rankPanel.revalidate(); rankPanel.repaint();
    }

    private JPanel rankRow(int rank, ComparisonResult r) {
        Color rankColor = r.avgScore >= 70 ? RED : r.avgScore >= 40 ? YELLOW : GREEN;
        Color rowBg     = (rank == 1 && r.avgScore >= 70) ? new Color(45, 10, 10) : SURFACE;

        JPanel row = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                if (r.avgScore >= 40) {
                    g2.setColor(rankColor);
                    g2.fillRect(0, 8, 3, getHeight() - 16);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        row.setBackground(rowBg);
        row.setOpaque(true);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), eb(10, 16, 10, 14)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        JLabel rankBadge = new JLabel(" #" + rank + " ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(rankColor.getRed(), rankColor.getGreen(), rankColor.getBlue(), 28));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        rankBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rankBadge.setForeground(rankColor);
        rankBadge.setBorder(eb(3, 5, 3, 5));
        rankBadge.setOpaque(false);
        left.add(rankBadge);
        left.add(lbl("  " + shortenName(r.fileA.fileName) + "  vs  " + shortenName(r.fileB.fileName), 12, TEXT_SEC, false));

        row.add(left, BorderLayout.WEST);
        row.add(lbl(String.format("%.1f%%", r.avgScore), 15, rankColor, true), BorderLayout.EAST);
        row.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { openDetail(r); }
            public void mouseEntered(MouseEvent e) { row.setBackground(CARD2); }
            public void mouseExited(MouseEvent e)  { row.setBackground(rowBg); }
        });
        return row;
    }

    // LOGIC for detailed analysis panel(Screen 3)
    private void openDetail(ComparisonResult r) {
        current = r;
        detailTitle.setText(r.fileA.fileName + "  vs  " + r.fileB.fileName);
        detailTitle.setForeground(TEXT);

        Color vc = r.verdict.equals("PLAGIARISED") ? RED : r.verdict.equals("SUSPICIOUS") ? YELLOW : GREEN;

        lcsVal.setText(    htmlMetric(String.format("%.1f%%", r.lcsScore),     INDIGO));
        jaccardVal.setText(htmlMetric(String.format("%.1f%%", r.jaccardScore), PURPLE));
        avgVal.setText(    htmlMetric(String.format("%.1f%%", r.avgScore),     CYAN));
        verdictVal.setText(htmlMetric(r.verdict, vc));

        codeAreaA.setText(r.fileA.rawCode); codeAreaA.setCaretPosition(0);
        codeAreaB.setText(r.fileB.rawCode); codeAreaB.setCaretPosition(0);
        suspiciousArea.setText(buildSuspiciousText(r));
        aiArea.setText(r.aiExplanation.isEmpty()
            ? "Click 'Ask AI' to get Groq AI analysis for this pair." : r.aiExplanation);
        cards.show(cardPanel, "DETAIL");
    }

    private String buildSuspiciousText(ComparisonResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("   Exact Matching Lines   \n\n");
        String[] lA = r.fileA.rawCode.split("\n"), lB = r.fileB.rawCode.split("\n");
        int found = 0;
        for (int i = 0; i < lA.length; i++) {
            String ca = lA[i].trim().replaceAll("\\s+", " ");
            if (ca.isEmpty() || ca.startsWith("//")) continue;
            for (int j = 0; j < lB.length; j++) {
                String cb = lB[j].trim().replaceAll("\\s+", " ");
                if (ca.equals(cb) && ca.length() > 10) {
                    sb.append("[A line ").append(i+1).append("]  ").append(ca).append("\n");
                    sb.append("[B line ").append(j+1).append("]  ").append(cb).append("\n");
                    sb.append("  ^ exact match\n\n");
                    found++; break;
                }
            }
        }
        if (found == 0) sb.append("No exact line matches found.\nSimilarity is at structure/token level.\n");
        else            sb.append("Total exact matching lines: ").append(found).append("\n");
        sb.append("\n   File Metadata   \n\n");
        sb.append(r.fileA.fileName).append("\n  Tokens        : ").append(r.fileA.tokens.size())
          .append("\n  Unique tokens : ").append(r.fileA.uniqueTokenCount(r.fileB)).append("\n\n");
        sb.append(r.fileB.fileName).append("\n  Tokens        : ").append(r.fileB.tokens.size())
          .append("\n  Unique tokens : ").append(r.fileB.uniqueTokenCount(r.fileA)).append("\n");
        return sb.toString();
    }

    // LOGIC for groq ai analysis
    private void runAIAnalysis() {
        if (current == null) return;
        runAiBtn.setEnabled(false);
        runAiBtn.setText(" Asking Groq AI...");
        aiArea.setText("Sending request to Groq.....\nUsually takes 3 to 8 seconds.....");
        ComparisonResult r = current;
        new Thread(() -> {
            String result = GroqClient.analyse(r);
            r.aiExplanation = result;
            SwingUtilities.invokeLater(() -> {
                aiArea.setText(result); aiArea.setCaretPosition(0);
                runAiBtn.setEnabled(true);
                runAiBtn.setText(" Ask AI — Who Copied? ");
            });
        }).start();
    }

    // Helper methods

    private ComparisonResult findResult(int i, int j) {
        for (ComparisonResult r : results) {
            int a = files.indexOf(r.fileA), b = files.indexOf(r.fileB);
            if ((a==i&&b==j)||(a==j&&b==i)) return r;
        }
        return null;
    }

    private String shortenName(String n) { return n.length() > 16 ? n.substring(0, 13) + "…" : n; }

    private String htmlMetric(String value, Color c) {
        return "<html><center><b style='color:" + hex(c) + ";font-size:20px'>" + value + "</b></center></html>";
    }

    private String hex(Color c) { return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue()); }

    private JLabel lbl(String text, int size, Color color, boolean bold) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        b.setForeground(bg == SURFACE ? TEXT_SEC : TEXT);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setContentAreaFilled(false); b.setOpaque(false);
        b.setBorder(eb(8, 14, 8, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton accentBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = !isEnabled() ? bg.darker().darker()
                           : getModel().isRollover() ? bg.brighter() : bg;
                GradientPaint gp = new GradientPaint(0, 0, base.brighter(), 0, getHeight(), base);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(fg);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setContentAreaFilled(false); b.setOpaque(false);
        b.setBorder(eb(10, 20, 10, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton navBtn(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? CARD2 : CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(BORDER); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        b.setForeground(TEXT_SEC);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setContentAreaFilled(false); b.setOpaque(false);
        b.setBorder(eb(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel pill(String text, Color fg, Color bg) {
        JLabel l = new JLabel("  " + text + "  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground()); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(fg); l.setBackground(bg);
        l.setOpaque(false); l.setBorder(eb(3, 2, 3, 2));
        return l;
    }

    private JPanel surfaceCard() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true), eb(16, 16, 16, 16)));
        return p;
    }

    private JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        sp.getViewport().setBackground(SURFACE);
        return sp;
    }

    private JTextArea codeArea() {
        JTextArea a = new JTextArea();
        a.setFont(new Font("Consolas", Font.PLAIN, 12));
        a.setBackground(new Color(12, 14, 26));
        a.setForeground(new Color(200, 210, 240));
        a.setCaretColor(INDIGO); a.setEditable(false);
        a.setBorder(eb(8, 12, 8, 12)); a.setTabSize(4);
        return a;
    }

    private JTextArea textArea() {
        JTextArea a = new JTextArea();
        a.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        a.setBackground(SURFACE); a.setForeground(TEXT_SEC);
        a.setEditable(false); a.setLineWrap(true); a.setWrapStyleWord(true);
        a.setBorder(eb(10, 12, 10, 12));
        return a;
    }

    private JPanel editorPanel(String title, JTextArea area, Color accentColor) {
        JPanel p = new JPanel(new BorderLayout(0, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setColor(CARD); g2.fillRect(0, 0, getWidth(), getHeight());
                // Top accent line
                GradientPaint gp = new GradientPaint(0,0,accentColor,getWidth()/2,0,accentColor.darker());
                g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), 2);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true), eb(12, 12, 12, 12)));
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleBar.setOpaque(false);
        titleBar.add(lbl(title, 12, TEXT_SEC, true));
        p.add(titleBar, BorderLayout.NORTH);
        p.add(scroll(area), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildScoreBox(JLabel lbl, String title, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD); g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                GradientPaint glow = new GradientPaint(0, 0,
                    new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),28), 0, getHeight()/2,
                    new Color(CARD.getRed(),CARD.getGreen(),CARD.getBlue(),0));
                g2.setPaint(glow); g2.fillRoundRect(0, 0, getWidth()-1, getHeight()/2, 10, 10);
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),70));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
            }
        };
        p.setOpaque(false); p.setBorder(eb(12, 10, 12, 10));
        JLabel titleLabel = lbl(title, 11, DIM, false);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JPanel inner = new JPanel(new GridBagLayout()); inner.setOpaque(false); inner.add(lbl);
        p.add(titleLabel, BorderLayout.NORTH);
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    private JPanel sectionHeader(String title, String icon) {
        JPanel h = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        h.setBackground(CARD); h.setBorder(eb(0, 0, 12, 0));
        h.add(lbl(icon + "  ", 13, DIM, false));
        h.add(lbl(title, 13, TEXT, true));
        return h;
    }

    private JPanel thresholdRow(String pct, String label, Color fg, Color bg) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false); row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel pctLabel = new JLabel("  " + pct + "  ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose(); super.paintComponent(g);
            }
        };
        pctLabel.setFont(new Font("Consolas", Font.PLAIN, 11));
        pctLabel.setForeground(fg); pctLabel.setOpaque(false); pctLabel.setBorder(eb(4,4,4,4));
        row.add(pctLabel, BorderLayout.WEST);
        row.add(lbl(label, 12, TEXT_SEC, true), BorderLayout.CENTER);
        return row;
    }

    private EmptyBorder eb(int t, int l, int b, int r) { return new EmptyBorder(t, l, b, r); }

    private void styleDivider(JSplitPane split) {
        split.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI() {
            public javax.swing.plaf.basic.BasicSplitPaneDivider createDefaultDivider() {
                return new javax.swing.plaf.basic.BasicSplitPaneDivider(this) {
                    @Override public void paint(Graphics g) {
                        g.setColor(BORDER); g.fillRect(0, 0, getWidth(), getHeight());
                        g.setColor(BORDER2);
                        int cx = getWidth()/2, cy = getHeight()/2;
                        g.fillOval(cx-3, cy-12, 6, 6);
                        g.fillOval(cx-3, cy-2,  6, 6);
                        g.fillOval(cx-3, cy+8,  6, 6);
                    }
                };
            }
        });
    }

    // Custom list cell renderer
    private class FileListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean foc) {
            super.getListCellRendererComponent(list, value, index, sel, foc);
            String v = value == null ? "" : value.toString();
            String[] parts = v.split("\t");
            String name  = parts.length > 0 ? parts[0] : v;
            String bytes = parts.length > 1 ? parts[1] + " bytes" : "";
            setText("<html><span style='color:" + hex(TEXT_SEC) + "'>📄 " + name + "</span>"
                  + "<span style='color:" + hex(DIM) + ";font-size:10px'>  " + bytes + "</span></html>");
            setBackground(sel ? INDIGO_DIM : (index % 2 == 0 ? SURFACE : new Color(26, 30, 48)));
            setForeground(TEXT);
            setBorder(eb(0, 8, 0, 8));
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setOpaque(true);
            return this;
        }
    }

    // Main function
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("ScrollBar.width", 8);
            UIManager.put("ScrollBar.thumb",         new Color(55, 60, 95));
            UIManager.put("ScrollBar.thumbHighlight", new Color(75, 80, 125));
            UIManager.put("ScrollBar.track",          new Color(16, 18, 32));
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(CodeHonorGUI::new);
    }
}