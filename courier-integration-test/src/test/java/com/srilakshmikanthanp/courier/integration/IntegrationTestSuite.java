package com.srilakshmikanthanp.courier.integration;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectPackages("com.srilakshmikanthanp.courier.integration")
@IncludeClassNamePatterns(".*Test")
public class IntegrationTestSuite {
}
