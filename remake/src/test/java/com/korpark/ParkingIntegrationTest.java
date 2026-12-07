package com.korpark;

import java.time.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static com.korpark.Models.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:parkingtest;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc @Transactional
class ParkingIntegrationTest {
    @Autowired ParkingService service;
    @Autowired JdbcTemplate db;
    @Autowired MockMvc mvc;
    @Test void entryExitAndPersistenceAgree() {
        long before=service.spaces().stream().filter(Space::occupied).count();
        int spot=service.enter(" 123 가 9999 ","compact");
        Visit v=service.activeVisits().stream().filter(x->x.plate().equals("123가9999")).findFirst().orElseThrow();
        db.update("UPDATE visit SET in_time=? WHERE id=?",service.now().minusMinutes(89),v.id());
        Quote preview=service.quote(v.id());Quote saved=service.exit(v.id());
        assertEquals(2100,saved.finalFee());assertEquals(preview.finalFee(),saved.finalFee());
        assertEquals(2100,db.queryForObject("SELECT final_fee FROM visit WHERE id=?",Integer.class,v.id()));
        assertEquals(before,service.spaces().stream().filter(Space::occupied).count());
        assertFalse(service.spaces().stream().filter(x->x.number()==spot).findFirst().orElseThrow().occupied());
        assertThrows(IllegalArgumentException.class,()->service.exit(v.id()));
    }
    @Test void duplicateAndFullLotDoNotCreateExtraVisits() {
        service.enter("11가9999","normal");
        assertThrows(IllegalArgumentException.class,()->service.enter("11가9999","normal"));
        int free=(int)service.spaces().stream().filter(x->!x.occupied()).count();
        for(int i=0;i<free;i++) service.enter("99가"+(1000+i),"normal");
        int before=service.visits().size();
        assertThrows(IllegalArgumentException.class,()->service.enter("11가8888","normal"));
        assertEquals(before,service.visits().size());
        assertEquals(20,service.spaces().stream().filter(Space::occupied).count());
    }
    @Test void expiredFutureAndValidPasses() {
        LocalDate day=service.today();
        service.saveMember("11가7777","시연","010-0000-0000",day.minusDays(30),day.minusDays(1),false);
        service.enter("11가7777","disabled");
        Visit v=service.activeVisits().stream().filter(x->x.plate().equals("11가7777")).findFirst().orElseThrow();
        assertEquals(1000,service.quote(v.id()).finalFee());
        service.saveMember("11가7777","시연","010-0000-0000",day.plusDays(1),day.plusDays(30),true);
        assertFalse(service.quote(v.id()).passApplied());
        service.saveMember("11가7777","시연","010-0000-0000",day,day,true);
        assertEquals(0,service.exit(v.id()).finalFee());
    }
    @Test void changedPolicyDoesNotRewriteCompletedFees() {
        Visit active=service.activeVisits().stream().filter(v->v.plate().equals("88바8888")).findFirst().orElseThrow();
        service.exit(active.id());
        int previous=db.queryForObject("SELECT final_fee FROM visit WHERE id=?",Integer.class,active.id());
        service.savePolicy(new Policy(30,1000,15,500,10000,50,50,20));
        assertEquals(previous,db.queryForObject("SELECT final_fee FROM visit WHERE id=?",Integer.class,active.id()));
        assertThrows(IllegalArgumentException.class,()->service.savePolicy(new Policy(0,2000,30,1000,1000,30,50,0)));
    }
    @Test @WithMockUser void allViewsRenderAndFiltersWork() throws Exception {
        for(String route:new String[]{"/","/operations","/history","/members","/settings","/members?edit=12가3456"})
            mvc.perform(get(route)).andExpect(status().isOk());
        long id=service.activeVisits().get(0).id();
        mvc.perform(get("/operations").param("selected",Long.toString(id))).andExpect(status().isOk());
        mvc.perform(get("/history").param("q","12가3456")).andExpect(model().attributeExists("visits"));
    }
    @Test void sessionLoginAndCsrfAreRequired() throws Exception {
        mvc.perform(get("/operations")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/login")).andExpect(status().isOk());
    }
    @Test void realCredentialsAuthenticateAndWrongPasswordFails() throws Exception {
        mvc.perform(formLogin().user("admin").password("parking-demo"))
            .andExpect(redirectedUrl("/")).andExpect(authenticated().withUsername("admin"));
        mvc.perform(formLogin().user("admin").password("incorrect"))
            .andExpect(redirectedUrl("/login?error")).andExpect(unauthenticated());
    }
    @Test @WithMockUser void entryPostRequiresCsrf() throws Exception {
        mvc.perform(post("/entry").param("plate","11가9999").param("carType","normal")).andExpect(status().isForbidden());
        mvc.perform(post("/entry").with(csrf()).param("plate","11가9999").param("carType","normal"))
            .andExpect(redirectedUrl("/operations")).andExpect(flash().attributeExists("success"));
    }
}
