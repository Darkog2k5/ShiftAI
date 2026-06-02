package bt.btl_ttnt_maven;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import javax.swing.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

//  DB CONFIG
class DBConfig {

    // Kết nối DB
    static final String HOST = "localhost";
    static final String PORT = "1433";
    static final String DB   = "QuanLyLichLamViec";
    static final String USER = "sa";
    static String PASS; 
    static {
        Properties prop = new Properties();
        try (InputStream input = new FileInputStream("db.properties")) {
            // Tải file properties lên bộ nhớ
            prop.load(input);
            // Lấy giá trị pass từ file ra dán vào biến PASS
            PASS = prop.getProperty("db.password");
        } catch (IOException ex) {
            System.out.println("Không tìm thấy file db.properties, sử dụng pass trống.");
            PASS = ""; 
        }
    }

    // Đường dẫn file JSON
    static final String INPUT_JSON  = "ai/input.json";
    static final String OUTPUT_JSON = "ai/output.json";

    // Cấu hình Python
    static final String PYTHON_EXE    = "python";
    static final String PYTHON_SCRIPT = "ai/engine.py";

    // URL JDBC
    static String buildUrl() {
        return "jdbc:sqlserver://" + HOST + ":" + PORT + ";"
             + "databaseName=" + DB + ";"
             + "encrypt=true;"                
             + "trustServerCertificate=true;"; 
    }

    static boolean testConnection() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            try (Connection c = DriverManager.getConnection(buildUrl(), USER, PASS)) {
                return c.isValid(3); // timeout 3 giây
            }
        } catch (Exception e) {
            Logger.getLogger(DBConfig.class.getName())
                  .log(Level.SEVERE, "Kết nối DB thất bại: " + e.getMessage(), e);
            return false;
        }
    }
}

//  MODEL CLASSES
class EmployeeInfo {
    int    employee_id;
    String full_name;
    EmployeeInfo(int id, String name) { employee_id = id; full_name = name; }
}

class ShiftInfo {
    int                shift_id;
    String             work_date;   // "yyyy-MM-dd"
    String             shift_type;  // "MORNING" | "AFTERNOON"
    List<EmployeeInfo> available_employees = new ArrayList<>();

    ShiftInfo(int id, String date, String type) {
        shift_id = id; work_date = date; shift_type = type;
    }
}

class ScheduleExport {
    int             schedule_id;
    List<ShiftInfo> shifts = new ArrayList<>();
    ScheduleExport(int id) { schedule_id = id; }
}

// 1 hàng kết quả phân ca – đọc từ output.json
class AssignedRow {
    String work_date;   // "2026-05-04"
    String morning;     // tên nhân viên ca sáng  (null nếu không phân được)
    String afternoon;   // tên nhân viên ca chiều (null nếu không phân được)
}

class ScheduleResult {
    int               schedule_id;
    List<AssignedRow> assignments = new ArrayList<>();
}

//  EXCEPTION
class DataExportException extends Exception {
    DataExportException(String msg)                  { super(msg); }
    DataExportException(String msg, Throwable cause) { super(msg, cause); }
}

//  DATA EXPORTER

class DataExporter {

    private static final Logger LOG = Logger.getLogger(DataExporter.class.getName());

    private static final String SQL =
        "SELECT sh.shift_id, " +
        "       CONVERT(VARCHAR(10), sh.work_date, 120) AS work_date, " +
        "       sh.shift_type, " +
        "       e.employee_id, " +
        "       e.full_name " +
        "FROM   Shifts sh " +
        "LEFT JOIN Availability a ON sh.shift_id   = a.shift_id " +
        "LEFT JOIN Employees    e ON a.employee_id = e.employee_id " +
        "WHERE  sh.schedule_id = ? " +
        "  AND  sh.status      = 'ACTIVE' " +
        "ORDER BY sh.work_date, sh.shift_type, e.employee_id";

    //  Xuất input.json từ DB
    public void exportToJson(int scheduleId) throws DataExportException {
        if (scheduleId <= 0)
            throw new DataExportException("scheduleId không hợp lệ: " + scheduleId);

        // Tạo thư mục "ai/" nếu chưa có
        ensureParentDir(DBConfig.INPUT_JSON);

        ScheduleExport export = new ScheduleExport(scheduleId);

        try (Connection conn = DriverManager.getConnection(
                    DBConfig.buildUrl(), DBConfig.USER, DBConfig.PASS);
             PreparedStatement ps = conn.prepareStatement(SQL)) {

            LOG.info("DB OK – xuất schedule_id=" + scheduleId);
            ps.setInt(1, scheduleId);

            try (ResultSet rs = ps.executeQuery()) {
                Map<Integer, ShiftInfo> map = new LinkedHashMap<>();

                while (rs.next()) {
                    int    sid  = rs.getInt("shift_id");
                    String date = rs.getString("work_date");
                    String type = rs.getString("shift_type");

                    ShiftInfo shift = map.computeIfAbsent(
                        sid, id -> new ShiftInfo(id, date, type));

                    int empId = rs.getInt("employee_id");
                    if (!rs.wasNull())
                        shift.available_employees.add(
                            new EmployeeInfo(empId, rs.getString("full_name")));
                }

                if (map.isEmpty())
                    LOG.warning("Không có ca ACTIVE nào cho schedule_id=" + scheduleId);

                export.shifts.addAll(map.values());
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE,
                "SQL lỗi | SQLState=" + e.getSQLState()
                + " | ErrorCode=" + e.getErrorCode(), e);
            throw new DataExportException("Lỗi đọc database: " + e.getMessage(), e);
        }

        // Ghi JSON ra input.json
        writeJson(DBConfig.INPUT_JSON, export);
        LOG.info("Đã ghi " + export.shifts.size() + " ca → " + DBConfig.INPUT_JSON);
    }

    //  Đọc output.json
    public Object[][] readResultJson() throws DataExportException {
        File f = new File(DBConfig.OUTPUT_JSON);
        if (!f.exists())
            throw new DataExportException(
                "Không tìm thấy file kết quả: " + f.getAbsolutePath());

        try (Reader r = new FileReader(f, StandardCharsets.UTF_8)) {
            ScheduleResult result = new Gson().fromJson(r, ScheduleResult.class);

            if (result == null || result.assignments == null || result.assignments.isEmpty())
                throw new DataExportException("output.json rỗng hoặc sai cấu trúc.");

            return result.assignments.stream()
                .map(row -> new Object[]{
                    formatDate(row.work_date),
                    row.morning   != null ? row.morning   : "— none —",
                    row.afternoon != null ? row.afternoon : "— none —"
                })
                .toArray(Object[][]::new);

        } catch (IOException e) {
            throw new DataExportException("Lỗi đọc output.json: " + e.getMessage(), e);
        }
    }

    // Helper
    private void writeJson(String path, Object obj) throws DataExportException {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping() // giữ nguyên ký tự tiếng Việt
                .create();
        try (FileWriter fw = new FileWriter(path, StandardCharsets.UTF_8)) {
            fw.write(gson.toJson(obj));
        } catch (IOException e) {
            throw new DataExportException("Lỗi ghi file " + path + ": " + e.getMessage(), e);
        }
    }

    // "2026-05-04" → "04/05/2026 (CN)"
    private String formatDate(String iso) {
        if (iso == null || iso.length() < 10) return iso != null ? iso : "";
        try {
            LocalDate d   = LocalDate.parse(iso);
            String[] days = {"CN","T2","T3","T4","T5","T6","T7"};
            String   dow  = days[d.getDayOfWeek().getValue() % 7];
            String[] p    = iso.split("-");
            return p[2] + "/" + p[1] + "/" + p[0] + " (" + dow + ")";
        } catch (Exception e) {
            return iso;
        }
    }

    private void ensureParentDir(String filePath) {
        File parent = new File(filePath).getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
    }
}


//  AI RUNNER

class AIRunner {

    private static final Logger LOG = Logger.getLogger(AIRunner.class.getName());

    private final String           pythonPath;
    private final String           scriptPath;
    private final File             workingDir;
    private final Consumer<String> onLogLine;
    private final Runnable         onSuccess;
    private final Consumer<String> onFailure;

    private PythonWorker worker;

    private AIRunner(Builder b) {
        pythonPath = b.pythonPath;
        scriptPath = b.scriptPath;
        workingDir = b.workingDir;
        onLogLine  = b.onLogLine != null ? b.onLogLine : l -> {};
        onSuccess  = b.onSuccess != null ? b.onSuccess : () -> {};
        onFailure  = b.onFailure != null ? b.onFailure : m -> {};
    }

    // Khởi động Python. Non-blocking – gọi từ EDT an toàn.
    public void run() {
        if (worker != null && !worker.isDone())
            throw new IllegalStateException("Đang có tiến trình Python chạy.");
        worker = new PythonWorker();
        worker.execute(); // SwingWorker.execute() trả về ngay, không block
    }

    public void cancel() {
        if (worker != null && !worker.isDone()) worker.cancel(true);
    }

    public boolean isRunning() {
        return worker != null && !worker.isDone();
    }

    // SwingWorker nội bộ

    private class PythonWorker extends SwingWorker<Integer, String> {
        private Process process;

        @Override
        protected Integer doInBackground() throws Exception {
            // Bước 1: Khởi động Python
            ProcessBuilder pb = new ProcessBuilder(pythonPath,"-u", scriptPath);
            pb.directory(workingDir);
            pb.redirectErrorStream(true); // stderr gộp vào stdout → 1 luồng đọc
            pb.environment().put("PYTHONIOENCODING", "utf-8");
            pb.environment().put("PYTHONUNBUFFERED", "1");

            try {
                process = pb.start();
                publish("[AI] Đã khởi động " + pythonPath + " " + scriptPath);
            } catch (IOException e) {
                publish("[ERROR] Không thể chạy Python: " + e.getMessage());
                LOG.log(Level.SEVERE, "ProcessBuilder thất bại", e);
                return -1;
            }

            // Bước 2: Đọc stdout từng dòng → publish lên EDT
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (isCancelled()) break;
                    publish(line);
                }
            }

            // Bước 3: Xử lý cancel
            if (isCancelled()) {
                if (process.isAlive()) process.destroyForcibly();
                return -2;
            }

            // Bước 4: Chờ Python thoát, trả exit code
            int code = process.waitFor();
            LOG.info("Python kết thúc, exit code=" + code);
            return code;
        }

        @Override
        protected void process(List<String> lines) {
            // Chạy trên EDT – gọi callback log, an toàn cập nhật UI
            lines.forEach(onLogLine::accept);
        }

        @Override
        protected void done() {
            // Chạy trên EDT
            try {
                int code = get(); // lấy kết quả từ doInBackground()
                if (code == 0) {
                    System.out.println("Đã chạy xong");
                    onSuccess.run();
                } else if (code == -2) {
                    onLogLine.accept("[AI] Đã huỷ.");
                } else {
                    onFailure.accept("Python kết thúc với exit code = " + code);
                }
            } catch (CancellationException e) {
                LOG.info("Worker bị cancel.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                onFailure.accept("Bị ngắt: " + e.getMessage());
            } catch (ExecutionException e) {
                LOG.log(Level.SEVERE, "Lỗi không mong đợi", e.getCause());
                onFailure.accept("Lỗi nội bộ: " + e.getCause().getMessage());
            }
        }
    }

    // ── Builder ────────────────────────────────────────────

    static class Builder {
        private String           pythonPath = DBConfig.PYTHON_EXE;
        private String           scriptPath = DBConfig.PYTHON_SCRIPT;
        private File             workingDir = new File(".");
        private Consumer<String> onLogLine;
        private Runnable         onSuccess;
        private Consumer<String> onFailure;

        Builder pythonPath(String v)           { pythonPath = v; return this; }
        Builder scriptPath(String v)           { scriptPath = v; return this; }
        Builder workingDir(File v)             { workingDir = v; return this; }
        Builder onLogLine(Consumer<String> v)  { onLogLine  = v; return this; }
        Builder onSuccess(Runnable v)          { onSuccess  = v; return this; }
        Builder onFailure(Consumer<String> v)  { onFailure  = v; return this; }

        AIRunner build() {
            if (!workingDir.isDirectory())
                throw new IllegalArgumentException("workingDir không hợp lệ: " + workingDir);
            return new AIRunner(this);
        }
    }
}