package com.slc.incd;

//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class WebSecurityConfig implements WebMvcConfigurer {

    @Autowired
    WebApplicationContext webApplicationContext;

    /*
     * 命名session key name
     */
    public final static String SESSION_KEY = "INCDSYSLOGIN";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
    }

}


    // @Bean
    // public SecurityInterceptor getSecurityInterceptor() {
    //     return new SecurityInterceptor();
    // }
        // InterceptorRegistration addInterceptor = registry.addInterceptor(getSecurityInterceptor());
        // // 排除配置
        // addInterceptor.excludePathPatterns("/login**");
        // addInterceptor.excludePathPatterns("/servlet/Login/login");
        // addInterceptor.excludePathPatterns("/servlet/Login/logout");
        // addInterceptor.excludePathPatterns("/error");
        // addInterceptor.excludePathPatterns("/servlet/api/**");

        // // TODO 靜態資源的排除
        // addInterceptor.excludePathPatterns("/css/**");
        // addInterceptor.excludePathPatterns("/js/**");
        // addInterceptor.excludePathPatterns("/images/**");
        // addInterceptor.excludePathPatterns("/pdf/**");
        // addInterceptor.excludePathPatterns("/plugins/**");

        // // 攔截配置
        // addInterceptor.addPathPatterns("/**");



    // private class SecurityInterceptor implements HandlerInterceptor {

    //     public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
    //             throws Exception {
    //         HttpSession session = request.getSession();
    //         if (session.getAttribute(SESSION_KEY) != null)
    //             return true;
    //         // 跳轉登入
    //         String url = "/login";
    //         //System.out.println("攔截未登入!");
    //         //System.out.println("ap name  =" + webApplicationContext.getApplicationName());
    //         response.sendRedirect(webApplicationContext.getApplicationName() + url);
    //         // request.getRequestDispatcher("Index.jsp").forward(request, response);
    //         return false;
    //     }
    // }
