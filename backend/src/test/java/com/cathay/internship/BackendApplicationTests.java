package com.cathay.internship;

import com.slc.incd.IncdApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = IncdApplication.class)
@ActiveProfiles("test")
public class BackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
