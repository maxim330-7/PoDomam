package io.github.maxim;

import io.github.maxim.config.HibernateConfig;
import io.github.maxim.config.PropertiesConfig;
import io.github.maxim.config.WebConfig;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {
    @Override
    protected Class<?>[] getRootConfigClasses() {
        // PropertiesConfig должен быть здесь, рядом с HibernateConfig
        return new Class[] { PropertiesConfig.class, HibernateConfig.class };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        // Здесь только WebConfig
        return new Class[] { WebConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }
}