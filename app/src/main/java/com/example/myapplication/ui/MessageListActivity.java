package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.adapter.MessageAdapter;
import com.example.myapplication.data.MessageRepository;
import com.example.myapplication.data.AnalyticsRepository;
import com.example.myapplication.model.Message;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MessageListActivity extends AppCompatActivity implements MessageAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private MessageAdapter adapter;
    private List<Message> messageList;
    private List<Message> filteredMessageList;
    private MessageRepository repository;
    private AnalyticsRepository analyticsRepository;
    private ProgressBar progressBar;
    private TextView emptyView;
    private EditText searchEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message_list);

        initViews();
        setupRecyclerView();
        loadData();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
        searchEditText = findViewById(R.id.searchEditText);
        repository = new MessageRepository(this);
        analyticsRepository = new AnalyticsRepository(this);
        
        // 设置搜索框监听器
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterMessages(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupRecyclerView() {
        messageList = new ArrayList<>();
        filteredMessageList = new ArrayList<>();
        adapter = new MessageAdapter(filteredMessageList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadData() {
        progressBar.setVisibility(View.VISIBLE);
        // 模拟异步加载数据
        Executors.newSingleThreadScheduledExecutor().schedule(() -> {
            List<Message> messages = repository.getAllMessages(this);
            runOnUiThread(() -> {
                if (messages != null && !messages.isEmpty()) {
                    messageList.clear();
                    messageList.addAll(messages);
                    
                    // 初始化分析数据
                    analyticsRepository.initializeMessageAnalytics(messages);
                    
                    // 更新过滤后的列表
                    filterMessages(searchEditText.getText().toString());
                    showContent();
                } else {
                    showEmptyState();
                }
                progressBar.setVisibility(View.GONE);
            });
        }, 1000, TimeUnit.MILLISECONDS);
    }

    /**
     * 根据搜索关键词过滤消息列表
     * @param query 搜索关键词
     */
    private void filterMessages(String query) {
        filteredMessageList.clear();
        
        if (query.isEmpty()) {
            // 如果搜索关键词为空，显示所有消息
            filteredMessageList.addAll(messageList);
        } else {
            // 根据昵称或内容过滤消息
            for (Message message : messageList) {
                if (message.getNickname().toLowerCase().contains(query.toLowerCase()) || 
                    message.getContent().toLowerCase().contains(query.toLowerCase())) {
                    filteredMessageList.add(message);
                }
            }
        }
        
        // 更新适配器的搜索关键词
        adapter.setSearchQuery(query);
        adapter.notifyDataSetChanged();
        
        // 更新空状态视图
        if (filteredMessageList.isEmpty()) {
            showEmptyState();
        } else {
            showContent();
        }
    }

    private void showContent() {
        recyclerView.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
    }

    private void showEmptyState() {
        recyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.VISIBLE);
    }

    @Override
    public void onItemClick(Message message) {
        // 记录消息点击
        analyticsRepository.recordClick(message.getId());
        
        // 标记消息为已读
        message.setUnread(false);
        adapter.notifyDataSetChanged();
        
        // 更新数据库中的未读状态
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                repository.updateMessageUnreadStatus(message.getId(), false);
            } catch (Exception e) {
                // 如果更新数据库失败，记录错误日志
                e.printStackTrace();
            }
        });

        // 跳转到备注页面
        Intent intent = new Intent(this, RemarkActivity.class);
        intent.putExtra("message_id", message.getId());
        intent.putExtra("nickname", message.getNickname());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 返回时刷新数据
        loadData();
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_dashboard) {
            Intent intent = new Intent(this, DashboardActivity.class);
            startActivity(intent);
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
}