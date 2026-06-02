package com.slc.incd;

import org.apache.catalina.Context;
import org.apache.catalina.webresources.ExtractingRoot;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


//處理 spring boot打包成war檔案，部屬在tomcat server上，第一次請求頁面會緩慢、第一次Restful api查詢DB資源緩慢問題 20220803 測是提交
//see also https://dirask.com/questions/Spring-Boot-2-4-Tomcat-9-is-serving-web-page-response-content-extremely-slow-for-first-API-requests-1XrwYp
@Configuration
public class TomcatConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> servletContainerCustomizer() {
        return (TomcatServletWebServerFactory container) -> {
            container.addContextCustomizers((Context context) -> {
                // This configuration is used to improve initialization performance.
                context.setResources(new ExtractingRoot());
                context.setReloadable(false);//實際上上線，class reload反而設定false會比較好，可參考https://tomcat.apache.org/tomcat-9.0-doc/config/context.html
            });
        };
    }
}

/* 參考資訊
 The first solution was to write simple logic to force pre-compilation for each JSP file - it solved only JSP views-based problems. It was required to run it always after Tomcat started (the solution is here).
Later, I have got the idea to check if Tomcat does not extract WAR package each time when some initialization is needed - the point to get that conclusion was the problem didn't occur with the exploded package / extracted package - it solved JSP and Hibernate slow request problem.

 */
