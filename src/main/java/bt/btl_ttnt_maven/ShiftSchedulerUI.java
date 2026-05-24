package bt.btl_ttnt_maven;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import static javax.swing.SwingConstants.CENTER;
import static javax.swing.SwingConstants.LEFT;

public class ShiftSchedulerUI extends JFrame {

    //  HẰNG SỐ GIAO DIỆN
    private static final int W          = 860;
    private static final int H          = 580;
    private static final int ROW_HEIGHT = 40;

    // Bảng màu
    private static final Color C_BG         = new Color(245, 247, 250);
    private static final Color C_TOP        = new Color(30,  41,  59);
    private static final Color C_ACCENT     = new Color(59,  130, 246);
    private static final Color C_ACCENT_HOV = new Color(37,  99,  235);
    private static final Color C_TH         = new Color(11, 5, 31);
    private static final Color C_ROW_ODD    = Color.WHITE;
    private static final Color C_ROW_EVEN   = new Color(241, 245, 249);
    private static final Color C_ROW_SEL    = new Color(219, 234, 254);
    private static final Color C_TEXT       = new Color(15,  23,  42);
    private static final Color C_TEXT_SUB   = new Color(100, 116, 139);

    private static final Font F_TITLE  = new Font("SansSerif", Font.BOLD,  15);
    private static final Font F_LABEL  = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font F_BTN    = new Font("SansSerif", Font.BOLD,  13);
    private static final Font F_COMBO  = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font F_TH     = new Font("SansSerif", Font.BOLD,  13);
    private static final Font F_TD     = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font F_STATUS = new Font("SansSerif", Font.PLAIN, 12);

    private static final Logger LOG = Logger.getLogger(ShiftSchedulerUI.class.getName());

    //  COMPONENT
    private JComboBox<String> comboWeek;
    private JButton           btnRunAI;
    private DefaultTableModel tableModel;
    private JTable            table;
    private JLabel            lblStatus;

    private AIRunner currentRunner; 

    // Constructor
    public ShiftSchedulerUI() {
        super("Lập Lịch Ca Làm – Shift Scheduler");
        setupFrame();
        buildUI();
        checkDbAndLoadWeeks(); // kết nối DB ngay khi khởi động
    }

    // Cấu hình JFrame
    private void setupFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(W, H);
        setMinimumSize(new Dimension(640, 420));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(C_BG);
    }

    // Ghép các panel
    private void buildUI() {
        add(buildNorthPanel(),  BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildSouthPanel(),  BorderLayout.SOUTH);
    }

    // NORTH – Tiêu đề + ComboBox + Nút Chạy AI

    private JPanel buildNorthPanel() {
        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(C_TOP);
        north.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("📅  Lập Lịch Ca Làm Tự Động");
        title.setFont(F_TITLE);
        title.setForeground(Color.WHITE);

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        ctrl.setOpaque(false);

        JLabel lbl = new JLabel("Chọn tuần:");
        lbl.setFont(F_LABEL);
        lbl.setForeground(new Color(203, 213, 225));

        comboWeek = buildComboBox();
        btnRunAI  = buildRunAIButton();

        ctrl.add(lbl);
        ctrl.add(comboWeek);
        ctrl.add(Box.createHorizontalStrut(6));
        ctrl.add(btnRunAI);

        north.add(title, BorderLayout.WEST);
        north.add(ctrl,  BorderLayout.EAST);
        return north;
    }

    private JComboBox<String> buildComboBox() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(F_COMBO);
        cb.setPreferredSize(new Dimension(240, 32));
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object val,
                    int idx, boolean sel, boolean foc) {
                super.getListCellRendererComponent(list, val, idx, sel, foc);
                setFont(F_COMBO);
                setBackground(sel ? C_ACCENT : new Color(30, 41, 59));
                setForeground(Color.WHITE);
                setBorder(new EmptyBorder(4, 10, 4, 10));
                return this;
            }
        });
        return cb;
    }

    private JButton buildRunAIButton() {
        JButton btn = new JButton("▶  Chạy AI") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() || getModel().isPressed()
                            ? C_ACCENT_HOV : C_ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(F_BTN);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(130, 32));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(this::onRunAIClicked);
        return btn;
    }

    // CENTER – JScrollPane > JTable

    private JScrollPane buildCenterPanel() {
        tableModel = new DefaultTableModel(
                new String[]{"Ngày", "Ca Sáng", "Ca Chiều"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(12, 16, 4, 16),
            BorderFactory.createLineBorder(new Color(226, 232, 240))
        ));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private void styleTable() {
        table.setRowHeight(ROW_HEIGHT);
        table.setFont(F_TD);
        table.setForeground(C_TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(C_ROW_SEL);
        table.setSelectionForeground(C_TEXT);
        table.setGridColor(new Color(226, 232, 240));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getTableHeader().setReorderingAllowed(false);

        // Header
        JTableHeader header = table.getTableHeader();
        header.setFont(F_TH);
        header.setPreferredSize(new Dimension(0, 44));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                l.setFont(F_TH);
                l.setBackground(C_TH);
                l.setForeground(Color.WHITE);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                l.setOpaque(true);
                return l;
            }
        });

        // Cell renderer: zebra striping + căn chỉnh
        DefaultTableCellRenderer cr = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setFont(F_TD);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                setBackground(sel ? C_ROW_SEL : (r % 2 == 0 ? C_ROW_ODD : C_ROW_EVEN));
                setForeground(sel ? C_TEXT : (c == 0 ? C_TEXT : C_TEXT_SUB));
                setHorizontalAlignment(c == 0 ? LEFT : CENTER);
                return this;
            }
        };
        for (int i = 0; i < 3; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(cr);

        table.getColumnModel().getColumn(0).setPreferredWidth(160);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(320);
    }

    // SOUTH – Thanh trạng thái
    private JPanel buildSouthPanel() {
        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(new Color(241, 245, 249));
        south.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
            new EmptyBorder(6, 20, 6, 20)
        ));

        lblStatus = new JLabel("Đang kiểm tra kết nối database...");
        lblStatus.setFont(F_STATUS);
        lblStatus.setForeground(C_TEXT_SUB);

        JLabel ver = new JLabel("v1.0.0");
        ver.setFont(new Font("SansSerif", Font.PLAIN, 11));
        ver.setForeground(new Color(148, 163, 184));

        south.add(lblStatus, BorderLayout.WEST);
        south.add(ver,       BorderLayout.EAST);
        return south;
    }

    //  SỰ KIỆN – Nút Chạy AI
    private void onRunAIClicked(ActionEvent e) {
        // Bước 1: Lấy schedule_id
        String selected = (String) comboWeek.getSelectedItem();
        if (selected == null || selected.isBlank()) {
            showError("Vui lòng chọn một tuần.");
            return;
        }
        int scheduleId = parseScheduleId(selected);
        if (scheduleId < 0) {
            showError("Không đọc được mã tuần từ: " + selected);
            return;
        }

        btnRunAI.setEnabled(false);
        setStatus("⏳  Đang đọc dữ liệu từ database...");

        // Bước 2: Xuất input.json (thao tác DB – đặt trong SwingWorker ngắn)
        DataExporter exporter = new DataExporter();
        SwingWorker<Void, Void> exportWorker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                exporter.exportToJson(scheduleId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get(); // ném exception nếu exportToJson thất bại
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    showError("Lỗi xuất dữ liệu:\n" + cause.getMessage());
                    setStatus("❌  Không thể đọc dữ liệu từ database.");
                    btnRunAI.setEnabled(true);
                    return;
                }

                // Bước 3: Gọi Python ngầm
                setStatus("⏳  Đang chạy AI (Python)...");
                runPython(scheduleId, exporter);
            }
        };
        exportWorker.execute();
    }

    // Khởi động AIRunner sau khi input.json đã sẵn sàng.
    private void runPython(int scheduleId, DataExporter exporter) {
        currentRunner = new AIRunner.Builder()
            .pythonPath(DBConfig.PYTHON_EXE)
            .scriptPath(DBConfig.PYTHON_SCRIPT)
            .workingDir(new File("."))
            .onLogLine(line -> setStatus("🐍 " + line))

            .onSuccess(() -> {
                // Python xong → đọc output.json → cập nhật bảng
                setStatus("⏳  Đang nạp kết quả...");
                try {
                    Object[][] data = exporter.readResultJson();
                    refreshTable(data);
                    setStatus("✅  Hoàn thành! Đã phân " + data.length
                            + " ngày cho schedule_id=" + scheduleId);
                } catch (DataExportException ex) {
                    showError("Lỗi đọc kết quả:\n" + ex.getMessage());
                    setStatus("❌  Không đọc được output.json.");
                } finally {
                    btnRunAI.setEnabled(true);
                }
            })

            .onFailure(msg -> {
                showError("Python thất bại:\n" + msg);
                setStatus("❌  " + msg);
                btnRunAI.setEnabled(true);
            })
            .build();

        currentRunner.run();
    }

    // Kết nối DB khi khởi động, nạp danh sách tuần
    private void checkDbAndLoadWeeks() {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return DBConfig.testConnection();
            }

            @Override
            protected void done() {
                try {
                    boolean ok = get();
                    if (ok) {
                        setStatus("✅  Kết nối database thành công.");
                        loadWeeksFromDB();
                    } else {
                        setStatus("⚠️  Không kết nối được DB.");
                        loadWeeksDemo();
                        showError("Không thể kết nối SQL Server.");
                    }
                } catch (Exception e) {
                    setStatus("⚠️  Lỗi kiểm tra DB: " + e.getMessage());
                    loadWeeksDemo();
                }
            }
        }.execute();
    }

    private void loadWeeksFromDB() {
        String sql = "SELECT schedule_id, start_date, end_date " +
                     "FROM Schedules ORDER BY start_date DESC";
        try (Connection conn = DriverManager.getConnection(
                    DBConfig.buildUrl(), DBConfig.USER, DBConfig.PASS);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            comboWeek.removeAllItems();
            int count = 0;
            while (rs.next()) {
                int    id    = rs.getInt("schedule_id");
                String start = rs.getString("start_date");  // "2026-05-04"
                String end   = rs.getString("end_date");
                // Format: "Tuần 1: 04/05 – 10/05/2026  [ID: 1]"
                comboWeek.addItem(buildComboLabel(id, start, end));
                count++;
            }

            if (count == 0) {
                setStatus("⚠️  DB kết nối OK nhưng chưa có dữ liệu Schedules.");
                loadWeeksDemo();
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi tải danh sách tuần", e);
            setStatus("⚠️  Lỗi tải danh sách tuần: " + e.getMessage());
            loadWeeksDemo();
        }
    }

    private void loadWeeksDemo() {
        comboWeek.removeAllItems();
        comboWeek.addItem("Tuần 1: 04/05 – 10/05/2026  [ID: 1]");
        comboWeek.addItem("Tuần 2: 11/05 – 17/05/2026  [ID: 2]");
        comboWeek.addItem("Tuần 3: 18/05 – 24/05/2026  [ID: 3]");
    }

    // Tạo nhãn ComboBox từ dữ liệu DB: "Tuần 1: 04/05 – 10/05/2026  [ID: 1]"
    private String buildComboLabel(int id, String startIso, String endIso) {
        return "Tuần " + id + ": "
             + formatShortDate(startIso) + " – "
             + formatShortDate(endIso)
             + "  [ID: " + id + "]";
    }

    // "2026-05-04" → "04/05/2026"
    private String formatShortDate(String iso) {
        if (iso == null || iso.length() < 10) return iso;
        String[] p = iso.split("-");
        return p[2] + "/" + p[1] + "/" + p[0];
    }

    //  TIỆN ÍCH

    /**
     * Xoá dữ liệu cũ, nạp dữ liệu mới vào JTable.
     * An toàn gọi từ EDT.
     *
     * @param data [row][0]=Ngày  [1]=Ca Sáng  [2]=Ca Chiều
     */
    public void refreshTable(Object[][] data) {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            for (Object[] row : data) tableModel.addRow(row);
        });
    }

    /** Cập nhật status bar – an toàn gọi từ bất kỳ luồng nào */
    public void setStatus(String msg) {
        SwingUtilities.invokeLater(() -> lblStatus.setText(msg));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    /** Trích schedule_id từ chuỗi dạng "...  [ID: 1]" */
    private int parseScheduleId(String s) {
        try {
            int start = s.lastIndexOf("ID:") + 3;
            int end   = s.lastIndexOf("]");
            return Integer.parseInt(s.substring(start, end).trim());
        } catch (Exception e) {
            return -1;
        }
    }

    //  Entry point
    public static void main(String[] args) {
        // Nạp JDBC driver
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "Không tìm thấy SQL Server JDBC driver!\n\n",
                "Thiếu thư viện", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            // Nimbus trông sạch hơn Metal mặc định
            try {
                for (UIManager.LookAndFeelInfo laf : UIManager.getInstalledLookAndFeels())
                    if ("Nimbus".equals(laf.getName())) {
                        UIManager.setLookAndFeel(laf.getClassName());
                        break;
                    }
            } catch (Exception ignored) {}

            new ShiftSchedulerUI().setVisible(true);
        });
    }
}