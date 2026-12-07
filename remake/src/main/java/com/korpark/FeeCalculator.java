package com.korpark;

import java.time.Duration;
import java.time.LocalDateTime;
import static com.korpark.Models.*;

public final class FeeCalculator {
    private FeeCalculator() {}
    public static Quote quote(Visit visit, LocalDateTime now, Policy p, boolean validPass) {
        long seconds = Math.max(0, Duration.between(visit.inTime(), now).getSeconds());
        long minutes = (seconds + 59) / 60;
        long days = minutes / 1440;
        long remainder = minutes % 1440;
        long original = days * p.dailyMax() + ((remainder > 0 || days == 0) ? partial(remainder, p) : 0);
        if (original > Integer.MAX_VALUE) throw new IllegalArgumentException("주차 기간이 너무 깁니다. 관리자 확인이 필요합니다.");
        int rate = validPass ? 100 : p.rate(visit.carType());
        int discount = (int) (original * rate / 100);
        return new Quote(visit, minutes, (int) original, rate, discount, (int) original-discount, validPass);
    }
    private static long partial(long minutes, Policy p) {
        long extra = Math.max(0, minutes - p.baseMinutes());
        long units = (extra + p.extraMinutes() - 1) / p.extraMinutes();
        return Math.min(p.dailyMax(), p.baseFee() + units * p.extraFee());
    }
}
