package com.koreait.koreaitparkingsystem.dao;

import com.koreait.koreaitparkingsystem.util.DBConnection;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Log4j2
class AdminDAOTest {
   private final AdminDAO dao = AdminDAO.INSTANCE;

    @Test
    void login() {
        log.info(dao.login("admin@1.com", "1234"));
    }

    @Test
    void updatePassword() {
    }
    @Test
    void getConnection(){
    }
}