package vn.edu.hau.test;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Mũi tên quay lại góc trên bên trái
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Tab "Trang chủ" ở dưới: quay về MainActivity (đang nằm ngay phía dưới trong back stack)
        findViewById(R.id.btn_home).setOnClickListener(v -> finish());

        // Tab "Trang cá nhân" đang ở chính màn này nên không cần xử lý thêm
    }
}