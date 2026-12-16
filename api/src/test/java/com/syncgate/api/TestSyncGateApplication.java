package com.syncgate.api;

import org.springframework.boot.SpringApplication;

public class TestSyncGateApplication {

	public static void main(String[] args) {
		SpringApplication.from(SyncGateApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
