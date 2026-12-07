package com.koreait.koreaitparkingsystem.vo;


import lombok.*;

import java.sql.Timestamp;

@Getter
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor

public class CarVO {
    private String carNumber;
    private String carTypeCode;
    private String driverName;
    private String phone;
}
