package com.openelements.issues.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI goodFirstIssueOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Good First Issue Provider API")
                        .description("REST API for discovering good first issues from open-source projects on GitHub. "
                                + "This service aggregates issues labeled as 'good first issue' from configured repositories "
                                + "and provides endpoints to query issues, contributors, and repository statistics.")
                        .version("2.0.0")
                        .contact(new Contact()
                                .name("Open Elements")
                                .url("https://github.com/OpenElements/good-first-issue-provider"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
