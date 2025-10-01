package com.edkaz;
import java.util.Random;

public class StressTest {
    public static final int INSERT_TIMES = 1000000;
    public static final int SEARCH_TIMES = 1000000;

    // generateRandomString()方法生成随机字符
    public static String generateRandomString() {
        // 定义出现在随机字符串中所有字符
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        // 指定随机字符串的长度
        int length = 10;
        StringBuilder result = new StringBuilder(length);
        // 随机数生成器
        Random random = new Random();

        for (int i = 0; i < length; ++i) {
            // 生成一个随机索引值, 用于从chars中选择字符
            int index = random.nextInt(chars.length());
            // 从chars中取出字符加入到结果中
            result.append(chars.charAt(index));
        }
        return result.toString();
    }

    /**
     * Runnable 是 Java 中的一个函数式接口，用于定义可以被线程执行的任务
     * implement Runnable表示
     * 这个类是一个可执行的任务
     * 可以在多线程的环境下运行
     * 必须重写run()方法
     * 适合用于并发测试、异步处理等场景
    */
    private static class InsertTask<K extends Comparable<K>, V> implements Runnable {
        private final SkipList<K, V> skipList;
        InsertTask(SkipList<K, V> skipList) {
            this.skipList = skipList;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void run() {
            for (int i = 0; i < INSERT_TIMES; ++i) {
                this.skipList.insertNode((K)generateRandomString(), (V)generateRandomString());
            }
        }
    }

    private static class SearchTask<K extends Comparable<K>, V> implements Runnable {
        private final SkipList<K, V> skipList;
        SearchTask(SkipList<K, V> skipList) {
            this.skipList = skipList;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void run() {
            for (int i = 0; i < INSERT_TIMES; ++i) {
                this.skipList.searchNode((K)generateRandomString());
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // 定义线程数量
        int numberOfThreads = 10;
        SkipList<String, String> skipList = new SkipList<>();

        // 记录插入节点任务开始前的时间
        long start1 = System.currentTimeMillis();
        Thread[] threads1 = new Thread[numberOfThreads];
        // 创建任务线程并执行
        for (int i = 0; i < numberOfThreads; ++i) {
            threads1[i] = new Thread(new InsertTask<String, String>(skipList));
            threads1[i].start();
        }
        // 等待所有线程执行完毕
        for (int i = 0; i < numberOfThreads; ++i) {
            // join() 方法让当前线程等待, 直到被调用join()的线程执行完毕
            threads1[i].join();
        }
        // 所有线程执行完毕, 记录结束时间
        long end1 = System.currentTimeMillis();
        // 打印任务执行时间
        System.out.print("一共有" + numberOfThreads + "个线程执行插入结点任务");
        System.out.print("插入" + INSERT_TIMES + "个数据耗时: ");
        System.out.println((end1 - start1) + "ms");

        // 记录搜索节点任务开始前的时间
        long start2 = System.currentTimeMillis();
        Thread[] threads2 = new Thread[numberOfThreads];
        // 创建任务线程并执行
        for (int i = 0; i < numberOfThreads; ++i) {
            threads2[i] = new Thread(new SearchTask<String, String>(skipList));
            threads2[i].start();
        }
        // 等待所有线程执行完毕
        for (int i = 0; i < numberOfThreads; ++i) {
            // join() 方法让当前线程等待, 直到被调用join()的线程执行完毕
            threads2[i].join();
        }
        // 所有线程执行完毕, 记录结束时间
        long end2 = System.currentTimeMillis();
        // 打印任务执行时间
        System.out.print("一共有" + numberOfThreads + "个线程执行插入结点任务");
        System.out.print("搜索" + SEARCH_TIMES + "个数据耗时: ");
        System.out.println((end2 - start2) +  "ms");
    }
}
