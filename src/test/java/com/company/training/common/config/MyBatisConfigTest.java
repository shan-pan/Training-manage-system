package com.company.training.common.config;

import com.mysql.cj.jdbc.Driver;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.SimpleDriverDataSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MyBatisConfigTest {

    @Test
    void allMapperXmlFilesLoad() throws Exception {
        SimpleDriverDataSource dataSource = new SimpleDriverDataSource(
                new Driver(),
                "jdbc:mysql://localhost:3306/training_db",
                "training_db",
                "200211");

        SqlSessionFactory factory = new MyBatisConfig().sqlSessionFactory(dataSource);

        assertNotNull(factory);
        assertNotNull(factory.getConfiguration().getMappedStatement(
                "com.company.training.modules.clazz.mapper.StudentClassMapper.countCourseForStudent"));
    }
}
