package org.lta.faultservice;

import org.springframework.boot.SpringApplication;

public class TestFaultserviceApplication {

    public static void main(String[] args) {
        SpringApplication.from(FaultserviceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
