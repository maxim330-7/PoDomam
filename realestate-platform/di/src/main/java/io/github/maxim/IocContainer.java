package io.github.maxim;
import org.reflections.Reflections;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class IocContainer {

    private static final Properties properties = new Properties();
    private static final Map<Class<?>, Object> container = new HashMap<>();
    private static final String BASE_PACKAGE = "io.github.maxim";

    static {
        init();
    }

    public static void init(){
        loadProperties();
        Set<Class<?>> components = scanComponents();
        Class<?>[] componentsSorted = sortedClassAutowireEnd(components);

        for (Class<?> component: componentsSorted) {
            Object objectComponent = createInstance(component);
            container.put(component, objectComponent);
        }

        for (Object object: container.values()) {
            injectAutowiredFields(object);
            injectAutowiredSetters(object);
            injectValues(object);
        }

    }

    private static Set<Class<?>> scanComponents() {
        Reflections reflections = new Reflections(BASE_PACKAGE);
        return reflections.getTypesAnnotatedWith(Component.class);
    }

    private static Boolean isClassAutowireConstructor(Class<?> clazz){
        Constructor<?> constructorAutowire = null;
        for (Constructor<?> constCom: clazz.getDeclaredConstructors()){
            constCom.setAccessible(true);
            if (constCom.isAnnotationPresent(Autowire.class)){
                constructorAutowire = constCom;
            }
        }
        return constructorAutowire != null;
    }


    private static Class<?>[] sortedClassAutowireEnd(Set<Class<?>> classes){
        Class<?>[] arrayClasses = classes.toArray(new Class<?>[0]);

        int slow = 0;
        int fast = 0;

        while (fast < arrayClasses.length){
            if (!isClassAutowireConstructor(arrayClasses[fast])){
                Class<?> temp = arrayClasses[slow];
                arrayClasses[slow] = arrayClasses[fast];
                arrayClasses[fast] = temp;
                slow++;
            }
            fast++;
        }

        return arrayClasses;
    }

    private static Object resolveDependency(Class<?> type) {
        if (container.containsKey(type)) {
            return container.get(type);
        }
        for (Object object: container.values()) {
            if (type.isAssignableFrom(object.getClass())) {
                return object;
            }
        }
        return null;
    }

    private static Object createInstance(Class<?> clazz) {
        try {
            Constructor<?> constructorAutowire = null;
            for (Constructor<?> constCom: clazz.getDeclaredConstructors()){
                constCom.setAccessible(true);
                if (constCom.isAnnotationPresent(Autowire.class)){
                    constructorAutowire = constCom;
                }
            }

            if (constructorAutowire != null){
                Class<?>[] parameterTypes = constructorAutowire.getParameterTypes();
                Object[] objects = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    objects[i] = resolveDependency(parameterTypes[i]);
                }
                return constructorAutowire.newInstance(objects);
            }else{
                Constructor<?> constructor = clazz.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void injectAutowiredSetters(Object object){
        for (Method method : object.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(Autowire.class)) {
                Class<?> paramType = method.getParameterTypes()[0];
                Object dependency = resolveDependency(paramType);
                method.setAccessible(true);
                try {
                    method.invoke(object, dependency);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private static void injectAutowiredFields(Object object){
        for (Field field : object.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(Autowire.class)) {
                Object dependency = resolveDependency(field.getType());
                field.setAccessible(true);
                try {
                    field.set(object, dependency);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private static void injectValues(Object object) {
        for (Field field : object.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(Value.class)) {
                String key = field.getAnnotation(Value.class).value();
                String value = properties.getProperty(key);
                field.setAccessible(true);
                try {
                    field.set(object, value);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T getBean(Class<T> clazz) {
        Object bean = resolveDependency(clazz);
        return (T) bean;
    }

    private static void loadProperties() {
        try (InputStream is = IocContainer.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (is != null) {
                properties.load(new InputStreamReader(is, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load application.properties", e);
        }
    }

}
