package vn.edu.hau.test.taikhoanlog;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

/** Database SQLite trên máy (file sturee.db), hiện có bảng tai_khoan. */
public class TaiKhoanDatabase extends SQLiteOpenHelper {

    private static final String TEN_FILE = "sturee.db";
    private static final int PHIEN_BAN = 1;

    private static final String BANG = "tai_khoan";
    private static final String[] COT_TAI_KHOAN = {"id", "ten_dang_nhap", "email"};

    private static TaiKhoanDatabase instance;

    /** Cả app dùng chung một kết nối database. */
    public static synchronized TaiKhoanDatabase lay(Context context) {
        if (instance == null) {
            instance = new TaiKhoanDatabase(context.getApplicationContext());
        }
        return instance;
    }

    private TaiKhoanDatabase(Context context) {
        super(context, TEN_FILE, null, PHIEN_BAN);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + BANG + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ten_dang_nhap TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + "email TEXT NOT NULL UNIQUE, "
                + "mat_khau_bam TEXT NOT NULL, "
                + "muoi TEXT NOT NULL, "
                + "tao_luc INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int banCu, int banMoi) {
        // Khi thêm bảng hoặc cột mới: tăng PHIEN_BAN rồi viết lệnh ALTER/CREATE TABLE ở đây
    }

    public boolean tenDaDung(String tenDangNhap) {
        return tim("ten_dang_nhap = ?", tenDangNhap) != null;
    }

    @Nullable
    public TaiKhoan timTheoEmail(String email) {
        return tim("email = ?", TaiKhoanLogic.chuanHoaEmail(email));
    }

    @Nullable
    public TaiKhoan timTheoId(long id) {
        return tim("id = ?", String.valueOf(id));
    }

    /** Tài khoản đăng ký đầu tiên trên máy, null nếu chưa có tài khoản nào. */
    @Nullable
    public TaiKhoan timCuNhat() {
        return tim("id = (SELECT MIN(id) FROM " + BANG + " WHERE id > ?)", "0");
    }

    /** Tạo tài khoản mới. Phải kiểm tra trùng tên và email trước khi gọi. */
    public TaiKhoan dangKy(String tenDangNhap, String email, String matKhau) {
        String emailChuan = TaiKhoanLogic.chuanHoaEmail(email);
        ContentValues giaTri = giaTriMatKhau(matKhau);
        giaTri.put("ten_dang_nhap", tenDangNhap);
        giaTri.put("email", emailChuan);
        giaTri.put("tao_luc", System.currentTimeMillis());
        long id = getWritableDatabase().insertOrThrow(BANG, null, giaTri);
        return new TaiKhoan(id, tenDangNhap, emailChuan);
    }

    /** Trả về null nếu email chưa đăng ký hoặc sai mật khẩu. */
    @Nullable
    public TaiKhoan dangNhap(String email, String matKhau) {
        TaiKhoan taiKhoan = timTheoEmail(email);
        if (taiKhoan == null) {
            return null;
        }
        try (Cursor c = getReadableDatabase().query(BANG, new String[]{"mat_khau_bam", "muoi"},
                "id = ?", new String[]{String.valueOf(taiKhoan.id)}, null, null, null)) {
            boolean dung = c.moveToFirst()
                    && TaiKhoanLogic.dungMatKhau(matKhau, c.getString(1), c.getString(0));
            return dung ? taiKhoan : null;
        }
    }

    public void doiMatKhau(String email, String matKhauMoi) {
        getWritableDatabase().update(BANG, giaTriMatKhau(matKhauMoi),
                "email = ?", new String[]{TaiKhoanLogic.chuanHoaEmail(email)});
    }

    private ContentValues giaTriMatKhau(String matKhau) {
        String muoi = TaiKhoanLogic.taoMuoi();
        ContentValues giaTri = new ContentValues();
        giaTri.put("muoi", muoi);
        giaTri.put("mat_khau_bam", TaiKhoanLogic.bamMatKhau(matKhau, muoi));
        return giaTri;
    }

    @Nullable
    private TaiKhoan tim(String dieuKien, String giaTri) {
        try (Cursor c = getReadableDatabase().query(BANG, COT_TAI_KHOAN,
                dieuKien, new String[]{giaTri}, null, null, null)) {
            return c.moveToFirst()
                    ? new TaiKhoan(c.getLong(0), c.getString(1), c.getString(2))
                    : null;
        }
    }
}
