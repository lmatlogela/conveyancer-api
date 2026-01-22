package gov.tdms.conveyancer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI conveyancerOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Conveyancer API")
                        .description("Title Deed Management – Conveyancer backend")
                        .version("v1"));
    }
}
