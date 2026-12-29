package com.health.healthplatform.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 距离计算工具类
 */
public class DistanceUtil {
    
    private static final double EARTH_RADIUS = 6371.0; // 地球半径（公里）
    
    /**
     * 计算两点之间的距离（公里）
     * 使用Haversine公式
     */
    public static double calculateDistance(BigDecimal lng1, BigDecimal lat1, 
                                          BigDecimal lng2, BigDecimal lat2) {
        if (lng1 == null || lat1 == null || lng2 == null || lat2 == null) {
            return Double.MAX_VALUE;
        }
        
        double lon1 = Math.toRadians(lng1.doubleValue());
        double lat1Rad = Math.toRadians(lat1.doubleValue());
        double lon2 = Math.toRadians(lng2.doubleValue());
        double lat2Rad = Math.toRadians(lat2.doubleValue());
        
        double dLat = lat2Rad - lat1Rad;
        double dLon = lon2 - lon1;
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }
    
    /**
     * 格式化距离显示
     */
    public static String formatDistance(double distance) {
        if (distance < 1) {
            return String.format("%.0f米", distance * 1000);
        } else {
            return String.format("%.2f公里", distance);
        }
    }
}

