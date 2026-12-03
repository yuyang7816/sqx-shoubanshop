package com.sqx.app.support;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;

/**
 * 单元测试基类（纯 Java / 轻量 Mock，不启动 Spring 上下文）。
 */
public abstract class BaseUnitTest {

    protected static void initTableInfo(Class<?>... entityClasses) {
        MybatisConfiguration configuration = new MybatisConfiguration();
        for (Class<?> entityClass : entityClasses) {
            TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), entityClass);
        }
    }
}
