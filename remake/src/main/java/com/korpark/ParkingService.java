package com.korpark;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import java.util.regex.Pattern;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.korpark.Models.*;

@Service
public class ParkingService {
    private final JdbcTemplate db;
    private final Clock clock;
    private static final Pattern PLATE = Pattern.compile("[0-9]{2,3}[가-힣][0-9]{4}");
    private static final Set<String> TYPES = Set.of("normal", "compact", "disabled", "electric");
    public ParkingService(JdbcTemplate db, Clock clock) { this.db=db; this.clock=clock; }
    public LocalDateTime now() { return LocalDateTime.now(clock); }
    public LocalDate today() { return LocalDate.now(clock); }
    public Policy policy() {
        return db.queryForObject("SELECT * FROM policy WHERE id=1", (r,n) -> new Policy(
            r.getInt("base_minutes"),r.getInt("base_fee"),r.getInt("extra_minutes"),r.getInt("extra_fee"),
            r.getInt("daily_max"),r.getInt("compact_discount"),r.getInt("disabled_discount"),r.getInt("electric_discount")));
    }
    private void lock() { db.queryForObject("SELECT id FROM policy WHERE id=1 FOR UPDATE", Integer.class); }
    private final RowMapper<Visit> visitMapper = (r,n) -> new Visit(r.getLong("id"),r.getString("plate"),
        r.getString("car_type"),r.getInt("space_number"),r.getTimestamp("in_time").toLocalDateTime(),
        r.getTimestamp("out_time")==null?null:r.getTimestamp("out_time").toLocalDateTime(),
        nullableInt(r,"original_fee"),nullableInt(r,"discount"),nullableInt(r,"final_fee"),r.getBoolean("pass_applied"));
    private static Integer nullableInt(ResultSet r,String key) throws SQLException { return (Integer) r.getObject(key); }
    public List<Visit> visits() { return db.query("SELECT * FROM visit ORDER BY in_time DESC, id DESC",visitMapper); }
    public List<Visit> activeVisits() { return db.query("SELECT * FROM visit WHERE out_time IS NULL ORDER BY in_time DESC, id DESC",visitMapper); }
    public List<Space> spaces() {
        Map<Integer,Visit> active = new HashMap<>();
        activeVisits().forEach(v -> active.put(v.spaceNumber(),v));
        return db.query("SELECT number FROM space ORDER BY number",(r,n)->new Space(r.getInt(1),active.get(r.getInt(1))));
    }
    public List<Member> members() {
        return db.query("SELECT * FROM member ORDER BY end_date DESC, plate",(r,n)->new Member(r.getString("plate"),
            r.getString("name"),r.getString("phone"),r.getDate("start_date").toLocalDate(),r.getDate("end_date").toLocalDate()));
    }
    public Member member(String plate) { return members().stream().filter(m->m.plate().equals(plate)).findFirst().orElse(null); }
    public boolean validPass(String plate) { Member m=member(plate); return m!=null && m.valid(today()); }
    public static String normalizePlate(String value) { return value==null?"":value.replaceAll("\\s+",""); }
    private static String checkedPlate(String value) {
        String plate=normalizePlate(value);
        if(!PLATE.matcher(plate).matches()) throw new IllegalArgumentException("차량번호를 확인해 주세요. 예: 12가3456 / 123가4567");
        return plate;
    }
    @Transactional
    public int enter(String input,String type) {
        String plate=checkedPlate(input);
        if(!TYPES.contains(type)) throw new IllegalArgumentException("차량 유형을 선택해 주세요.");
        lock();
        if(db.queryForObject("SELECT COUNT(*) FROM visit WHERE active_plate=?",Integer.class,plate)>0)
            throw new IllegalArgumentException("이미 주차 중인 차량입니다. 출차 후 다시 입차해 주세요.");
        List<Integer> free=db.queryForList("SELECT number FROM space WHERE number NOT IN (SELECT active_space FROM visit WHERE active_space IS NOT NULL) ORDER BY number",Integer.class);
        if(free.isEmpty()) throw new IllegalArgumentException("현재 만차입니다. 빈자리가 생기면 입차할 수 있습니다.");
        int spot=free.get(0);
        db.update("INSERT INTO visit (plate,car_type,space_number,in_time,active_plate,active_space) VALUES (?,?,?,?,?,?)",plate,type,spot,now(),plate,spot);
        return spot;
    }
    public Quote quote(long id) {
        List<Visit> found=db.query("SELECT * FROM visit WHERE id=?",visitMapper,id);
        if(found.isEmpty()||!found.get(0).active()) throw new IllegalArgumentException("출차할 수 있는 주차 기록이 없습니다.");
        Visit v=found.get(0);
        return FeeCalculator.quote(v,now(),policy(),validPass(v.plate()));
    }
    @Transactional
    public Quote exit(long id) {
        lock();
        Quote q=quote(id);
        int updated=db.update("UPDATE visit SET out_time=?,original_fee=?,discount=?,final_fee=?,pass_applied=?,active_plate=NULL,active_space=NULL WHERE id=? AND out_time IS NULL",now(),q.originalFee(),q.discount(),q.finalFee(),q.passApplied(),id);
        if(updated!=1) throw new IllegalArgumentException("이미 출차된 차량입니다.");
        return q;
    }
    @Transactional
    public void saveMember(String input,String name,String phone,LocalDate start,LocalDate end,boolean editing) {
        String plate=checkedPlate(input);
        if(name==null||name.isBlank()||name.length()>50) throw new IllegalArgumentException("이름은 1~50자로 입력해 주세요.");
        if(phone==null||!phone.matches("[0-9-]{9,20}")) throw new IllegalArgumentException("연락처를 숫자와 하이픈으로 입력해 주세요.");
        if(start==null||end==null||end.isBefore(start)) throw new IllegalArgumentException("이용 종료일은 시작일 이후여야 합니다.");
        lock();
        boolean exists=member(plate)!=null;
        if(!editing && exists) throw new IllegalArgumentException("이미 등록된 차량입니다. 목록에서 수정해 주세요.");
        if(editing && !exists) throw new IllegalArgumentException("수정할 정기권을 찾을 수 없습니다.");
        if(editing) db.update("UPDATE member SET name=?,phone=?,start_date=?,end_date=? WHERE plate=?",name.trim(),phone,start,end,plate);
        else db.update("INSERT INTO member VALUES (?,?,?,?,?)",plate,name.trim(),phone,start,end);
    }
    @Transactional
    public void deleteMember(String plate) {
        lock();
        if(db.update("DELETE FROM member WHERE plate=?",plate)!=1) throw new IllegalArgumentException("삭제할 정기권을 찾을 수 없습니다.");
    }
    @Transactional
    public void savePolicy(Policy p) {
        if(p.baseMinutes()<1||p.baseMinutes()>1440||p.extraMinutes()<1||p.extraMinutes()>1440)
            throw new IllegalArgumentException("기본·추가 시간은 1~1440분으로 입력해 주세요.");
        if(p.baseFee()<0||p.extraFee()<0||p.dailyMax()<p.baseFee()||p.dailyMax()>1000000||p.extraFee()>1000000)
            throw new IllegalArgumentException("요금은 0원 이상이며 최대요금은 기본요금 이상, 100만원 이하여야 합니다.");
        if(p.compactDiscount()<0||p.compactDiscount()>100||p.disabledDiscount()<0||p.disabledDiscount()>100||p.electricDiscount()<0||p.electricDiscount()>100)
            throw new IllegalArgumentException("할인율은 0~100%로 입력해 주세요.");
        lock();
        db.update("UPDATE policy SET base_minutes=?,base_fee=?,extra_minutes=?,extra_fee=?,daily_max=?,compact_discount=?,disabled_discount=?,electric_discount=? WHERE id=1",p.baseMinutes(),p.baseFee(),p.extraMinutes(),p.extraFee(),p.dailyMax(),p.compactDiscount(),p.disabledDiscount(),p.electricDiscount());
    }
}
