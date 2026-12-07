package com.korpark;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import static com.korpark.Models.*;

class FeeCalculatorTest {
    private final LocalDateTime in=LocalDateTime.of(2026,12,7,10,0);
    private final Policy policy=new Policy(60,2000,30,1000,15000,30,50,0);
    private Visit visit(String type) {return new Visit(1,"12가3456",type,1,in,null,null,null,null,false);}
    @ParameterizedTest @CsvSource({"0,2000","30,2000","60,2000","61,3000","90,3000","91,4000","1440,15000","1441,17000","2880,30000","2881,32000"})
    void timeBoundaries(long minutes,int expected) {
        assertEquals(expected,FeeCalculator.quote(visit("normal"),in.plusMinutes(minutes),policy,false).finalFee());
    }
    @Test void partialMinuteRoundsUp() {
        assertEquals(3000,FeeCalculator.quote(visit("normal"),in.plusHours(1).plusSeconds(1),policy,false).finalFee());
    }
    @Test void discountIsAppliedOnceAfterCap() {
        Quote q=FeeCalculator.quote(visit("compact"),in.plusHours(24),policy,false);
        assertEquals(15000,q.originalFee());assertEquals(4500,q.discount());assertEquals(10500,q.finalFee());
    }
    @Test void validPassOverridesCarDiscount() {
        Quote q=FeeCalculator.quote(visit("disabled"),in.plusHours(3),policy,true);
        assertEquals(100,q.rate());assertEquals(0,q.finalFee());assertTrue(q.passApplied());
    }
}
