package com.korpark;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import static com.korpark.Models.*;

@Controller
public class ParkingController {
    private final ParkingService service;
    public ParkingController(ParkingService service) {this.service=service;}
    @ModelAttribute public void shared(Model model) {
        model.addAttribute("now",service.now());model.addAttribute("today",service.today());
        model.addAttribute("dateLabel",service.today().format(DateTimeFormatter.ofPattern("yyyy.MM.dd EEEE",java.util.Locale.KOREAN)));
    }
    private String page(Model model,String view,String title,String subtitle) {
        model.addAttribute("page",view);model.addAttribute("pageTitle",title);model.addAttribute("subtitle",subtitle);
        return view;
    }
    @GetMapping("/login") String login() {return "login";}
    @GetMapping("/") String dashboard(Model m) {
        List<Space> spaces=service.spaces();List<Visit> visits=service.visits();
        long occupied=spaces.stream().filter(Space::occupied).count();
        m.addAttribute("spaces",spaces);m.addAttribute("occupied",occupied);m.addAttribute("total",spaces.size());
        m.addAttribute("available",spaces.size()-occupied);m.addAttribute("occupancy",spaces.isEmpty()?0:Math.round(100.0*occupied/spaces.size()));
        m.addAttribute("todayEntries",visits.stream().filter(v->v.inTime().toLocalDate().equals(service.today())).count());
        m.addAttribute("revenue",visits.stream().filter(v->!v.active()&&v.outTime().toLocalDate().equals(service.today())).mapToLong(v->v.finalFee()).sum());
        m.addAttribute("recent",visits.stream().limit(5).toList());
        m.addAttribute("longStays",service.activeVisits().stream().filter(v->v.longStay(service.now())).count());
        return page(m,"dashboard","주차 현황","주차장의 지금을 한눈에 확인하세요.");
    }
    @GetMapping("/operations") String operations(@RequestParam(defaultValue="") String q,@RequestParam(required=false) Long selected,Model m) {
        String keyword=ParkingService.normalizePlate(q);
        m.addAttribute("q",q);m.addAttribute("active",service.activeVisits().stream().filter(v->v.plate().contains(keyword)).toList());
        m.addAttribute("available",service.spaces().stream().filter(s->!s.occupied()).count());
        if(selected!=null) {try{m.addAttribute("quote",service.quote(selected));}catch(IllegalArgumentException e){m.addAttribute("error",e.getMessage());}}
        return page(m,"operations","입출차 관리","차량 등록부터 정산까지, 한곳에서 처리하세요.");
    }
    @PostMapping("/entry") String entry(@RequestParam String plate,@RequestParam String carType,RedirectAttributes flash) {
        try{int n=service.enter(plate,carType);flash.addFlashAttribute("success",ParkingService.normalizePlate(plate)+" 차량이 P"+String.format("%02d",n)+"에 입차했습니다.");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());flash.addFlashAttribute("entryPlate",plate);}
        return "redirect:/operations";
    }
    @PostMapping("/exit/{id}") String exit(@PathVariable long id,RedirectAttributes flash) {
        try{Quote q=service.exit(id);flash.addFlashAttribute("success",q.visit().plate()+" 출차 완료 · 정산 금액 "+String.format("%,d",q.finalFee())+"원");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/operations";
    }
    @GetMapping("/history") String history(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="all") String status,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,Model m) {
        m.addAttribute("q",q);m.addAttribute("status",status);m.addAttribute("from",from);m.addAttribute("to",to);
        if(from!=null&&to!=null&&from.isAfter(to)) m.addAttribute("error","시작일은 종료일 이전이어야 합니다.");
        m.addAttribute("visits",service.visits().stream().filter(v->v.plate().contains(ParkingService.normalizePlate(q)))
            .filter(v->status.equals("all")||(status.equals("active")&&v.active())||(status.equals("exited")&&!v.active()))
            .filter(v->from==null||!v.inTime().toLocalDate().isBefore(from)).filter(v->to==null||!v.inTime().toLocalDate().isAfter(to)).toList());
        return page(m,"history","이용 기록","차량별 입출차 내역과 정산 결과를 확인하세요.");
    }
    @GetMapping("/members") String members(@RequestParam(defaultValue="") String q,@RequestParam(required=false) String edit,Model m) {
        List<Member> all=service.members();
        m.addAttribute("members",all.stream().filter(v->v.plate().contains(ParkingService.normalizePlate(q))||v.name().contains(q)).toList());
        m.addAttribute("validCount",all.stream().filter(v->v.valid(service.today())).count());
        m.addAttribute("totalMembers",all.size());m.addAttribute("q",q);
        m.addAttribute("editing",edit==null?null:service.member(edit));
        return page(m,"members","정기권 관리","이용 기간과 회원 정보를 간편하게 관리하세요.");
    }
    @PostMapping("/members") String member(@RequestParam String plate,@RequestParam String name,@RequestParam String phone,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
        @RequestParam(defaultValue="false") boolean editing,RedirectAttributes flash) {
        try{service.saveMember(plate,name,phone,startDate,endDate,editing);flash.addFlashAttribute("success",editing?"정기권 정보를 수정했습니다.":"새 정기권을 등록했습니다.");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/members";
    }
    @PostMapping("/members/delete") String delete(@RequestParam String plate,RedirectAttributes flash) {
        try{service.deleteMember(plate);flash.addFlashAttribute("success","정기권을 삭제했습니다. 기존 이용 기록은 유지됩니다.");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/members";
    }
    @GetMapping("/settings") String settings(Model m) {m.addAttribute("policy",service.policy());return page(m,"settings","요금 설정","주차 요금과 차량 유형별 할인 기준을 설정하세요.");}
    @PostMapping("/settings") String settings(@RequestParam int baseMinutes,@RequestParam int baseFee,@RequestParam int extraMinutes,
        @RequestParam int extraFee,@RequestParam int dailyMax,@RequestParam int compactDiscount,@RequestParam int disabledDiscount,
        @RequestParam int electricDiscount,RedirectAttributes flash) {
        try{service.savePolicy(new Policy(baseMinutes,baseFee,extraMinutes,extraFee,dailyMax,compactDiscount,disabledDiscount,electricDiscount));flash.addFlashAttribute("success","요금 설정을 저장했습니다. 이후 출차 정산부터 적용됩니다.");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/settings";
    }
}
