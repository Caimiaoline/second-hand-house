package com.grp.sptv;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.grp.sptv.mapper")
public class SptvApplication {

	public static void main(String[] args) {
		SpringApplication.run(SptvApplication.class, args);
	}

}
