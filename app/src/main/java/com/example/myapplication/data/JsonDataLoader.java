package com.example.myapplication.data;

import android.content.Context;
import android.content.res.AssetManager;
import com.example.myapplication.model.Message;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;

public class JsonDataLoader {
    
    /**
     * 从assets目录加载消息数据
     */
    public static List<Message> loadMessagesFromAssets(Context context) {
        try {
            AssetManager assetManager = context.getAssets();
            InputStream inputStream = assetManager.open("messages.json");
            InputStreamReader reader = new InputStreamReader(inputStream);
            
            Gson gson = new Gson();
            Type listType = new TypeToken<List<Message>>(){}.getType();
            List<Message> messages = gson.fromJson(reader, listType);
            
            reader.close();
            inputStream.close();
            
            return messages;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}