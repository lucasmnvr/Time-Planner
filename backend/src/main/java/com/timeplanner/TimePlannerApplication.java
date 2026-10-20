package com.timeplanner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TimePlannerApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(TimePlannerApplication.class, args);
    }
}
