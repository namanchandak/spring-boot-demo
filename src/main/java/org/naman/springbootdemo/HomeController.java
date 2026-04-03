package org.naman.springbootdemo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {
    @RequestMapping("/")
    public String index()
    {
        System.out.println(appName +"  app name");
        String viewName = getViewName();
        return viewName;
    }
    private String getViewName()
    {
        return "index.html";
    }

    @Value("${spring.application.name}")
    private String appName;
}
