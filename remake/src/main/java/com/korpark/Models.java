package com.korpark;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Models {
    public record Policy(int baseMinutes, int baseFee, int extraMinutes, int extraFee,
                         int dailyMax, int compactDiscount, int disabledDiscount, int electricDiscount) {
        public int rate(String type) { return switch (type) {
            case "compact" -> compactDiscount; case "disabled" -> disabledDiscount;
            case "electric" -> electricDiscount; default -> 0;
        }; }
    }
    public record Visit(long id, String plate, String carType, int spaceNumber, LocalDateTime inTime,
                        LocalDateTime outTime, Integer originalFee, Integer discount, Integer finalFee, boolean passApplied) {
        public String typeLabel() { return Models.typeLabel(carType); }
        public String spaceLabel() { return "P" + String.format("%02d", spaceNumber); }
        public String inLabel() { return inTime.format(DateTimeFormatter.ofPattern("MM.dd HH:mm")); }
        public String outLabel() { return outTime == null ? "—" : outTime.format(DateTimeFormatter.ofPattern("MM.dd HH:mm")); }
        public boolean active() { return outTime == null; }
        public String durationLabel(LocalDateTime now) {
            long m = Math.max(0, Duration.between(inTime, outTime == null ? now : outTime).toMinutes());
            return m < 60 ? m + "분" : (m / 60) + "시간 " + (m % 60) + "분";
        }
        public boolean longStay(LocalDateTime now) { return Duration.between(inTime, now).toHours() >= 24; }
    }
    public record Space(int number, Visit visit) {
        public boolean occupied() { return visit != null; }
        public String label() { return "P" + String.format("%02d", number); }
    }
    public record Member(String plate, String name, String phone, LocalDate startDate, LocalDate endDate) {
        public boolean valid(LocalDate date) { return !date.isBefore(startDate) && !date.isAfter(endDate); }
        public String status(LocalDate date) { return date.isBefore(startDate) ? "이용 예정" : valid(date) ? "이용 중" : "만료"; }
        public String maskedPhone() { return phone.length() >= 8 ? phone.substring(0, 3) + "-****-" + phone.substring(phone.length()-4) : phone; }
    }
    public record Quote(Visit visit, long minutes, int originalFee, int rate, int discount, int finalFee, boolean passApplied) {}
    public static String typeLabel(String type) { return switch (type) {
        case "compact" -> "경차"; case "disabled" -> "장애인"; case "electric" -> "전기차"; default -> "일반";
    }; }
}
