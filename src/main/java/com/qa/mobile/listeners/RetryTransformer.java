package com.qa.mobile.listeners;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Applies {@link RetryAnalyzer} to every {@code @Test} method automatically.
 * <p>
 * Without this, every test class would need to remember to write
 * {@code @Test(retryAnalyzer = RetryAnalyzer.class)} on each method - easy
 * to forget on new tests. Registering this transformer once (see
 * testng.xml) means retry behaviour is consistent across the whole suite
 * and controlled purely by the {@code retryCount} config value.
 */
public class RetryTransformer implements IAnnotationTransformer {

    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
                           Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }
}
