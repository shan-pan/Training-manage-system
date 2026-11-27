package com.company.training;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan({
        "com.company.training.modules.auth.mapper",
        "com.company.training.modules.student.mapper",
        "com.company.training.modules.teacher.mapper",
        "com.company.training.modules.course.mapper",
        "com.company.training.modules.clazz.mapper",
        "com.company.training.modules.order.mapper",
        "com.company.training.modules.interaction.mapper",
        "com.company.training.modules.community.mapper",
        "com.company.training.modules.information.mapper",
        "com.company.training.modules.practice.mapper",
        "com.company.training.modules.learning.mapper",
        "com.company.training.modules.dashboard.mapper",
        "com.company.training.modules.message.mapper",
        "com.company.training.modules.moderation.mapper",
        "com.company.training.modules.file.mapper"
})
@EnableScheduling
@EnableTransactionManagement // 启用事务管理
public class TrainingApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrainingApplication.class, args);
    }
}