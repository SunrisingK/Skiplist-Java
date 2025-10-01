package com.edkaz;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

/**
 * Unit test for simple App
 */
public class AppTest extends TestCase{
    /**
     * 创建测试用例
     * @param testName 用例名
    */
    public AppTest(String testName) {
        super (testName);
    }
    /**
     * super 关键字的主要作用:
     * ✅ 调用父类构造方法 - 在子类构造方法中初始化父类部分
     * ✅ 访问父类成员变量 - 当子类有同名变量时区分访问
     * ✅ 调用父类方法 - 在方法重写时扩展而不是完全替换父类逻辑
     * ✅ 实现代码复用 - 利用父类已有功能，添加子类特有行为
     * /

    /**
     * @return 测试套件
    */
    public static Test suite() {
        return new TestSuite(AppTest.class);
    }

    public void testApp() {
        assertTrue(true);
    }
}
