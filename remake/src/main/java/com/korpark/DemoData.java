package com.korpark;

import java.time.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class DemoData implements ApplicationRunner {
    private final JdbcTemplate db;
    private final Clock clock;
    DemoData(JdbcTemplate db,Clock clock) { this.db=db;this.clock=clock; }
    @Override @Transactional
    public void run(ApplicationArguments args) {
        if(db.queryForObject("SELECT COUNT(*) FROM policy",Integer.class)>0) return;
        db.update("INSERT INTO policy VALUES (1,60,2000,30,1000,15000,30,50,0)");
        for(int i=1;i<=20;i++) db.update("INSERT INTO space VALUES (?)",i);
        LocalDateTime now=LocalDateTime.now(clock);
        LocalDate today=now.toLocalDate();
        db.update("INSERT INTO member VALUES (?,?,?,?,?)","12가3456","김주차","010-0000-1234",today.minusDays(7),today.plusDays(23));
        db.update("INSERT INTO member VALUES (?,?,?,?,?)","34나7890","이코리아","010-0000-5678",today.minusDays(40),today.minusDays(10));
        db.update("INSERT INTO member VALUES (?,?,?,?,?)","56다1234","박정기","010-0000-9012",today.minusDays(5),today.plusDays(25));
        String[] plates={"12가3456","34나7890","56다1234","78라5678","90마1234","88바8888","77사7777","66아6666","55자5555","44차4444","123하4567","23호4567"};
        String[] types={"normal","electric","compact","normal","disabled","electric","compact","normal","disabled","normal","normal","compact"};
        int[] slots={1,2,4,5,7,8,10,11,13,15,18,20};
        for(int i=0;i<plates.length;i++) {
            LocalDateTime in=now.minusMinutes(i==4?1500:35+i*23);
            db.update("INSERT INTO visit (plate,car_type,space_number,in_time,active_plate,active_space) VALUES (?,?,?,?,?,?)",plates[i],types[i],slots[i],in,plates[i],slots[i]);
        }
        for(int i=0;i<6;i++) {
            LocalDateTime out=today.atTime(8,0).plusMinutes(i*41);
            if(out.isAfter(now)) out=now.minusMinutes(10+i*8);
            db.update("INSERT INTO visit (plate,car_type,space_number,in_time,out_time,original_fee,discount,final_fee,pass_applied) VALUES (?,?,?,?,?,?,?,?,?)",(20+i)+"가"+(1000+i),"normal",3,out.minusMinutes(90),out,3000,0,3000,false);
        }
    }
}
