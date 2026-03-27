package com.wuye.fee.config;



import org.springframework.boot.autoconfigure.data.redis.LettuceClientConfigurationBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


import static io.lettuce.core.ReadFrom.REPLICA_PREFERRED;


@Configuration // 标注这是配置类
public class RedisConfig {

    @Bean
    public LettuceClientConfigurationBuilderCustomizer clientConfigurationBuilderCustomizer() {
        return builder -> builder.readFrom(REPLICA_PREFERRED);
    }
}
