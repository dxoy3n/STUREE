package vn.edu.hau.test;

import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class PersonalInfoActivity extends AppCompatActivity {

    private EditText edtTen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_info);

        edtTen = findViewById(R.id.edt_username);
        edtTen.setText(HoSo.layTen(this));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_edit_profile).setOnClickListener(v -> luuTen());
    }

    private void luuTen() {
        String ten = edtTen.getText().toString().trim();
        if (ten.isEmpty()) {
            edtTen.setError(getString(R.string.st_name_empty));
            return;
        }
        HoSo.luuTen(this, ten);
        DialogUtil.hienThanhCong(this, R.string.st_saved, 1500, this::finish);
    }
}