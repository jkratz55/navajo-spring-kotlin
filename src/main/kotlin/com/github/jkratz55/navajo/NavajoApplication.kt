package com.github.jkratz55.navajo

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.EnableAspectJAutoProxy
import org.springframework.scheduling.annotation.EnableScheduling

@ConfigurationPropertiesScan
@EnableAspectJAutoProxy
@SpringBootApplication
class NavajoApplication

fun main(args: Array<String>) {
	runApplication<NavajoApplication>(*args)
}
