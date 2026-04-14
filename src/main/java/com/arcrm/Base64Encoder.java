package com.arcrm;

import org.springframework.boot.SpringApplication;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

public class Base64Encoder {
    public static void main(String[] args) {
        System.out.println("Hello World");
        List<String> l = new ArrayList<>();
        l.add("1");
        l.add("2");
        System.out.println(l.stream().filter(s->s.equals("1")).collect(Collectors.toList()));

        SpringApplication.run(ARCRMApplication.class, args);
    }
}
