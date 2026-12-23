package vn.edu.hau.test.taikhoanlog;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.regex.Pattern;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Các quy tắc của tài khoản, không phụ thuộc Android nên test được bằng JUnit. */
public final class TaiKhoanLogic {

    public static final int MAT_KHAU_TOI_THIEU = 6;

    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}");
    private static final int SO_VONG_BAM = 20000;
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private TaiKhoanLogic() {
    }

    /** "  An@Gmail.com " và "an@gmail.com" là cùng một email. */
    public static String chuanHoaEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean emailHopLe(String email) {
        return EMAIL.matcher(email).matches();
    }

    /** Che email để hiện ở màn OTP: "namyejun@gmail.com" thành "nam*****@gmail.com". */
    public static String cheEmail(String email) {
        int viTriA = email.indexOf('@');
        int soChuHien = Math.min(3, viTriA - 1);
        return email.substring(0, Math.max(0, soChuHien)) + "*****" + email.substring(viTriA);
    }

    /** Mã OTP 4 số, có thể bắt đầu bằng số 0. */
    public static String taoOtp() {
        return String.format(Locale.ROOT, "%04d", NGAU_NHIEN.nextInt(10000));
    }

    /** Chuỗi ngẫu nhiên trộn vào mật khẩu, để hai người trùng mật khẩu vẫn có mã băm khác nhau. */
    public static String taoMuoi() {
        byte[] muoi = new byte[16];
        NGAU_NHIEN.nextBytes(muoi);
        return sangHex(muoi);
    }

    /** Băm mật khẩu một chiều: database chỉ lưu kết quả này, không lưu mật khẩu gốc. */
    public static String bamMatKhau(String matKhau, String muoi) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    matKhau.toCharArray(), tuHex(muoi), SO_VONG_BAM, 160);
            return sangHex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Không băm được mật khẩu", e);
        }
    }

    public static boolean dungMatKhau(String matKhau, String muoi, String maBam) {
        return MessageDigest.isEqual(tuHex(bamMatKhau(matKhau, muoi)), tuHex(maBam));
    }

    private static String sangHex(byte[] mang) {
        StringBuilder sb = new StringBuilder();
        for (byte b : mang) {
            sb.append(String.format(Locale.ROOT, "%02x", b));
        }
        return sb.toString();
    }

    private static byte[] tuHex(String hex) {
        byte[] mang = new byte[hex.length() / 2];
        for (int i = 0; i < mang.length; i++) {
            mang[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return mang;
    }
}
