package com.edkaz;
import java.io.*;               // java中的输入输出包 
import java.util.ArrayList;     // 动态数组
import java.util.Collections;   // 集合工具类, 提供sort(), reverse(), shuffle()等方法
import java.util.Random;        // 生成随机数
import java.util.Scanner;       // 输入扫描器

/**
 * 泛型编程
 * K extends Comparable<K>表示类型K必须实现 Comparable<K> 接口 
 * 或者继承自实现了 Comparable<K> 的类, 这是一个类型边界的约束
*/
public class SkipList<K extends Comparable<K>, V> {
    /**
     * Node类, 用于实际存储数据
     * @param <K>
     * @param <V>
    */
    private static class Node<K extends Comparable<K>, V> {
        private final K key;
        private V value;
        private final ArrayList<Node<K, V>> forwards;

        /**
         * 初始化前向指针数组，用于存储跳表节点在各层的下一个节点引用
         * 创建一个包含 (level + 1) 个元素的ArrayList，所有元素初始化为null
         * Collections.nCopies(level + 1, null)创建一个不可变的列表
         * 包含 (level + 1) 个null元素
         * 再通过new ArrayList<>(...)将不可变列表转换为可变的ArrayList
        */
        public Node(K key, V value, int level) {
            this.key = key;
            this.value = value;
            this.forwards = new ArrayList<>(Collections.nCopies(level + 1, null));
        }

        public K getKey() { return this.key; }

        public V getValue() { return this.value; }

        public void setValue(V value) { this.value = value; }
    }

    private static final int MAX_LEVEL = 32;                // 跳表最大高度为32
    private final Node<K, V> header;                        // 跳表头结点
    private int nodeCount;                                  // 跳表结点计数
    private int skipListLevel;                              // 当前跳表的层级数
    private static final String STORE_FILE = "./store";     // 跳表数据持久存储的路径

    // Skiplist初始化方法
    public SkipList() {
        this.header = new Node<>(null, null, MAX_LEVEL);
        this.nodeCount = 0;
        this.skipListLevel = 0;
    }

    // 返回跳表中的结点数量
    public int size() {
        return this.nodeCount;
    }

    // 创建Node方法
    private Node<K, V> createNode(K key, V value, int level) {
        return new Node<>(key, value, level);
    }

    // 分配Node层级的方法
    private static int generateNodeLevel() {
        int level = 1;
        Random random = new Random();
        // 生成一个在 [0, 2) 范围内的随机整数, 即生成 0 或 1
        while (random.nextInt(2) == 1) {
            ++level;
        }
        return Math.min(level, MAX_LEVEL);
    }

    /**
     * 向跳表中插入一个键值对, 如果key已经存在于跳表中, 则更新value
     * @param key 键
     * @param value 值
     * @return 返回插入是否成功
    */
    // synchronized 关键字保证线程安全, 同一时间只有一个线程能执行此方法
    public synchronized boolean insertNode(K key, V value) {
        Node<K, V> current = this.header;
        ArrayList<Node<K, V>> updateList = new ArrayList<>(Collections.nCopies(MAX_LEVEL + 1, null));

        for (int i = this.skipListLevel; i >= 0; --i) {
            while (current.forwards.get(i) != null && current.forwards.get(i).getKey().compareTo(key) < 0) {
                current = current.forwards.get(i);
            }
            updateList.set(i, current);
        }

        current = current.forwards.get(0);
        boolean flag = false;
        // 如果key已经在跳表里了
        if (current != null && current.getKey().compareTo(key) == 0) {
            current.setValue(value);
            flag = true;
        }
        else {
            // 生成结点随机层数
            int randomLevel = generateNodeLevel();
            if (current == null || current.getKey().compareTo(key) != 0) {
                if (randomLevel > this.skipListLevel) {
                    for (int i = this.skipListLevel + 1; i < randomLevel + 1; ++i) {
                        updateList.set(i, header);
                    }
                    this.skipListLevel = randomLevel;
                }
                Node<K, V> insertNode = createNode(key, value, randomLevel);
                // 修改跳表中的指针指向
                for (int i = 0; i <= randomLevel; ++i) {
                    insertNode.forwards.set(i, updateList.get(i).forwards.get(i));
                    updateList.get(i).forwards.set(i, insertNode);
                }
                ++nodeCount;
                flag = true;
            }
        }
        return flag;
    }

    /**
     * 删除跳表中的<key, value>键值对
     * @param key 键值
     * @return boolean
    */
    public synchronized boolean deleteNode(K key) {
        boolean flag = false;
        Node<K, V> current = this.header;
        ArrayList<Node<K, V>> updateList = new ArrayList<>(Collections.nCopies(MAX_LEVEL + 1, null));
        for (int i =this.skipListLevel; i >= 0; --i) {
            while (current.forwards.get(i) != null && current.forwards.get(i).getKey().compareTo(key) < 0) {
                current = current.forwards.get(i);    
            }
            updateList.set(i, current);     // 记录每一层需要更新的前驱节点
        }

        current = current.forwards.get(0);
        // 搜索到key
        if (current != null && current.getKey().compareTo(key) == 0) {
            for (int i = 0; i < this.skipListLevel; ++i) {
                if (updateList.get(i).forwards.get(i) != current) break;
                updateList.get(i).forwards.set(i, current.forwards.get(i));
            }
            while (this.skipListLevel > 0 && this.header.forwards.get(this.skipListLevel) == null) {
                this.skipListLevel--;
            }
            this.nodeCount--;
            flag = true;
        }
        return flag;
    }

    /**
     * 搜索跳表中是否存在<key, value>键值对
     * @param key 键值
     * @return boolean
    */
    public boolean searchNode(K key) {
        Node<K, V> current = this.header;
        for (int i = this.skipListLevel; i >= 0; --i) {
            while (current.forwards.get(i) != null && current.forwards.get(i).getKey().compareTo(key) < 0) {
                current = current.forwards.get(i);
            }
        }
        current = current.forwards.get(0);
        return current != null && current.getKey().compareTo(key) == 0;
    }

    /**
     * 获取跳表中<key, value>键值对中的value
     * @param key 键值
     * @return key存在就返回相应的value, 不存在就返回null
    */
    public V getNode(K key) {
        V value = null;
        Node<K, V> current = this.header;
        for (int i = this.skipListLevel; i >= 0; --i) {
            while (current.forwards.get(i) != null && current.forwards.get(i).getKey().compareTo(key) < 0) {
                current = current.forwards.get(i);
            }
        }

        current = current.forwards.get(0);
        if (current != null && current.getKey().compareTo(key) == 0) {
            value = current.getValue();
        }
        return value;
    }

    // 持久存储数据
    public void dumpFile() {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(STORE_FILE))) {
            Node<K, V> node = this.header.forwards.get(0);
            while (node != null) {
                String data = node.getKey() + ":" + node.getValue() + ";";
                bufferedWriter.write(data);
                bufferedWriter.newLine();
                node = node.forwards.get(0);
            }
        }
        catch (IOException e) {
            throw new RuntimeException("Failed to dump file", e);
        }
    }

    /**
     * 判断读取的字符串是否合法
     * @param data 字符串
     * @return boolean
    */
    private boolean isValidString(String data) {
        boolean flag = true;
        if (data == null || data.isEmpty()) {
            flag = false;
        }
        else if (!data.contains(":")) {
            flag = false;
        }
        return flag;
    }

    @SuppressWarnings("unchecked")
    private Node<K, V> getKeyValueFromString(String data) {
        if (!isValidString(data)) return null;
        String substring1 = data.substring(0, data.indexOf(":"));
        K key = (K) substring1;
        String substring2 = data.substring(data.indexOf(":") + 1, data.length() - 1);
        V value = (V) substring2;
        return new Node<>(key, value, 1);
    } 

    // 从文本中读取数据
    public void loadFile() {
        File file = new File(STORE_FILE);
        int totalLines = 0;
        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
            String data;
            while ((data = bufferedReader.readLine()) != null) {
                totalLines++;

                // 跳过空行和注释行
                String trimmedData = data.trim();
                if (trimmedData.isEmpty()) continue;
                if (trimmedData.startsWith("#")) continue;
                if(trimmedData.startsWith("//")) continue;

                System.out.println(data);
                Node<K, V> node = this.getKeyValueFromString(data);
                if (node != null) {
                    this.insertNode(node.getKey(), node.getValue());
                }

                // 每处理100行输出一次进度
                if (totalLines % 100 == 0) {
                    System.out.println("已处理 " + totalLines + " 行...");
                }
            }
        }
        catch (IOException e) {
            throw new RuntimeException("Failed to read file", e);
        }
    }

    public void displayList() {
        // 从最上层向下遍历跳表
        for (int i = this.skipListLevel; i >= 0; --i) {
            Node<K, V> node = this.header.forwards.get(i);
            System.out.print("Level " + i + ": ");
            // 遍历当前层的所有结点
            while (node != null) {
                System.out.print(node.getKey() + ":" + node.getValue() + ";");
                // 移动到下一个结点
                node = node.forwards.get(i);
            }
            System.out.println();   // 当前层遍历结束, 换行
        }
    }

    public static void main(String[] args) {
        SkipList<String, String> skipList = new SkipList<>();
        Scanner sc = new Scanner(System.in);

        // 输入 -1 表示结束
        String command = sc.nextLine();
        while (!command.equals("-1")) {
            String[] commandList = command.split(" ");
            switch (commandList[0]) {
                case "insert": {
                    boolean bool = skipList.insertNode(commandList[1], commandList[2]);
                    if (bool) {
                        System.out.println("key: " + commandList[1] + " value: " + commandList[2] + " insertion success!");
                    } else {
                        System.out.println("key: " + commandList[1] + " value: " + commandList[2] + " insertion failed!");
                    }
                    break;
                }
                case "delete": {
                    boolean bool = skipList.deleteNode(commandList[1]);
                    if (bool) {
                        System.out.println("key: " + commandList[1] + "deleted!");
                    } else {
                        System.out.println("key: " + commandList[1] + "not in the skipList");
                    }
                    break;
                }
                case "search": {
                    boolean bool = skipList.searchNode(commandList[1]);
                    if (bool) {
                        System.out.println("key: " + commandList[1] + "searched!");
                    } else {
                        System.out.println("key: " + commandList[1] + "not in the skipList");
                    }
                    break;
                }
                case "get": {
                    boolean bool = skipList.searchNode(commandList[1]);
                    if (!bool) {
                        System.out.println("key: " + commandList[1] + "not in the skipList");
                    } else {
                        String node = skipList.getNode(commandList[1]);
                        if (node != null) {
                            System.out.println("key: " + commandList[1] + "has the value of" + node);
                        }
                    }
                    break;
                }
                case "dump": {
                    skipList.dumpFile();
                    System.out.println("Already saved the skipList");
                    break;
                }
                case "count": {
                    int size = skipList.size();
                    System.out.println("skipList has " + size + " nodes");
                    break;
                }
                case "load": {
                    skipList.loadFile();
                    break;
                }
                default: {
                    System.out.println("************* skipList *************");
                    skipList.displayList();
                    System.out.println("************************************");
                    break;
                }
            }
            command = sc.nextLine();
        }
        sc.close();
        System.out.println("任务结束......");
    }
}
