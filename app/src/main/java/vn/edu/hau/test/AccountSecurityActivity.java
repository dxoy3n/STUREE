package vn.edu.hau.test;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AccountSecurityActivity extends AppCompatActivity {

    private TextView tvTenPhu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_security);

        tvTenPhu = findViewById(R.id.tv_username_sub);

        findViewById(R.id.btn_back1).setOnClickListener(v -> finish());

        findViewById(R.id.btn_personal_info).setOnClickListener(v ->
                startActivity(new Intent(this, PersonalInfoActivity.class)));

        // Đổi mật khẩu: mở màn hình mới
        findViewById(R.id.btn_change_password).setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class)));

        // Xóa tài khoản: chưa làm, hiện thông báo tạm
        findViewById(R.id.btn_lock_account).setOnClickListener(v ->
                Toast.makeText(this, R.string.st_coming_soon, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvTenPhu.setText(HoSo.layTen(this));
    }
}