package com.example.myapplication.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;
import com.example.myapplication.data.MessageRepository;
import com.example.myapplication.model.UserRemark;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RemarkActivity extends AppCompatActivity {
    private EditText remarkEditText;
    private Button saveButton;
    private int messageId;
    private MessageRepository repository;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remark);

        try {
            messageId = getIntent().getIntExtra("message_id", -1);
        } catch (Exception e) {
            // 如果无法解析为整数，则尝试从字符串解析
            try {
                String messageIdStr = getIntent().getStringExtra("message_id");
                messageId = Integer.parseInt(messageIdStr);
            } catch (NumberFormatException ex) {
                messageId = -1;
            }
        }
        
        if (messageId == -1) {
            Toast.makeText(this, "无效的消息ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        repository = new MessageRepository(getApplication());
        executorService = Executors.newSingleThreadExecutor();

        remarkEditText = findViewById(R.id.remarkEditText);
        saveButton = findViewById(R.id.saveButton);

        loadExistingRemark();

        saveButton.setOnClickListener(v -> saveRemark());
    }

    private void loadExistingRemark() {
        executorService.execute(() -> {
            String existingRemark = repository.getUserRemark(messageId);
            runOnUiThread(() -> {
                if (existingRemark != null) {
                    remarkEditText.setText(existingRemark);
                }
            });
        });
    }

    private void saveRemark() {
        String remark = remarkEditText.getText().toString().trim();
        
        // 显示保存进度
        runOnUiThread(() -> {
            saveButton.setEnabled(false);
            saveButton.setText("保存中...");
        });
        
        executorService.execute(() -> {
            try {
                repository.saveUserRemark(messageId, remark);
                
                runOnUiThread(() -> {
                    Toast.makeText(RemarkActivity.this, "备注保存成功", Toast.LENGTH_SHORT).show();
                    saveButton.setEnabled(true);
                    saveButton.setText("保存备注");
                    finish();
                });
            } catch (Exception e) {
                // 如果保存失败，显示错误信息
                runOnUiThread(() -> {
                    Toast.makeText(RemarkActivity.this, "备注保存失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    saveButton.setEnabled(true);
                    saveButton.setText("保存备注");
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}