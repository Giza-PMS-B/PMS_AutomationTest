package POM.Tests;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.BrowserUtils;
import utils.DriverFactory;
import org.testng.annotations.Test;

public class ValidationsTests {

    @Test
    public void testcase1(){
        System.out.println("test");
        DriverFactory.InitializeDriver();
        BrowserUtils.navigateToUrl(System.getProperty("baseUrl"));
    }

    @BeforeMethod
    public void setup(){
        System.out.println("before");
    }

    @AfterMethod
    public void teardown(){
        System.out.println("after");
        DriverFactory.quitDriver();
    }
}
