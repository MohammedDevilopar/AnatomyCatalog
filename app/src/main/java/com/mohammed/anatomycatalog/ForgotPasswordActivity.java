package com.mohammed.anatomycatalog;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
// استيراد كلاس البايندينغ التلقائي للواجهة
import com.example.anatomycatalog.DatabaseHelper;
import com.mohammed.anatomycatalog.databinding.ActivityForgotPasswordBinding;

public class ForgotPasswordActivity extends AppCompatActivity {

    private ActivityForgotPasswordBinding binding;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        databaseHelper = new DatabaseHelper(this);

        binding.btnResetPasswordSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String user = binding.etResetUsername.getText().toString().trim();
                String newPass = binding.etNewPassword.getText().toString().trim();
                String confirmPass = binding.etConfirmNewPassword.getText().toString().trim();

                if(user.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                    Toast.makeText(ForgotPasswordActivity.this, "الرجاء تعبئة جميع الحقول", Toast.LENGTH_SHORT).show();
                    return;
                }

                if(!newPass.equals(confirmPass)) {
                    binding.etConfirmNewPassword.setError("كلمتا السر غير متطابقتين!");
                    return;
                }

                if(newPass.length() < 6) {
                    binding.etNewPassword.setError("كلمة السر يجب أن تكون 6 خانات أو أكثر");
                    return;
                }

                boolean isUpdated = databaseHelper.updatePassword(user, newPass);
                if(isUpdated) {
                    Toast.makeText(ForgotPasswordActivity.this, "تم تغيير كلمة السر بنجاح!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "فشل التحديث! اسم المستخدم غير صحيح", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}