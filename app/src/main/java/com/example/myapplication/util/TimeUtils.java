package com.example.myapplication.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TimeUtils {
    
    /**
     * 格式化时间显示
     * 实现以下规则：
     * 1 分钟内：刚刚
     * 1 小时内：xx 分钟前
     * 今天：xx:xx
     * 昨天：昨天 xx:xx
     * 7 天内：x 天前
     * 其他：MM-dd
     */
    public static String formatTime(String timeString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = sdf.parse(timeString);
            
            Calendar now = Calendar.getInstance();
            Calendar msgCalendar = Calendar.getInstance();
            msgCalendar.setTime(date);
            
            // 计算时间差（毫秒）
            long diffInMillis = now.getTimeInMillis() - msgCalendar.getTimeInMillis();
            long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillis);
            long diffInHours = TimeUnit.MILLISECONDS.toHours(diffInMillis);
            long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);
            
            // 1分钟内显示"刚刚"
            if (diffInMinutes < 1) {
                return "刚刚";
            }
            
            // 1小时内显示"xx分钟前"
            if (diffInHours < 1) {
                return diffInMinutes + "分钟前";
            }
            
            // 获取今天的日期（将时分秒置为0）
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);
            
            // 获取消息的日期（将时分秒置为0）
            Calendar msgDate = Calendar.getInstance();
            msgDate.setTime(date);
            msgDate.set(Calendar.HOUR_OF_DAY, 0);
            msgDate.set(Calendar.MINUTE, 0);
            msgDate.set(Calendar.SECOND, 0);
            msgDate.set(Calendar.MILLISECOND, 0);
            
            // 计算消息日期与今天的日期差
            long daysDiff = TimeUnit.MILLISECONDS.toDays(today.getTimeInMillis() - msgDate.getTimeInMillis());
            
            // 今天显示 HH:mm
            if (daysDiff == 0) {
                SimpleDateFormat todayFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                return todayFormat.format(date);
            }
            
            // 昨天显示 "昨天 HH:mm"
            if (daysDiff == 1) {
                SimpleDateFormat yesterdayFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                return "昨天 " + yesterdayFormat.format(date);
            }
            
            // 7天内显示 "x天前"
            if (daysDiff <= 7 && daysDiff > 1) {
                return daysDiff + "天前";
            }
            
            // 其他情况显示 MM-dd
            SimpleDateFormat historyFormat = new SimpleDateFormat("MM-dd", Locale.getDefault());
            return historyFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return timeString;
        }
    }
}