package vn.edu.hau.test.taikhoanlog;

/** Một tài khoản đã đăng ký. */
public class TaiKhoan {

    public final long id;
    public final String tenDangNhap;
    public final String email;

    public TaiKhoan(long id, String tenDangNhap, String email) {
        this.id = id;
        this.tenDangNhap = tenDangNhap;
        this.email = email;
    }
}
