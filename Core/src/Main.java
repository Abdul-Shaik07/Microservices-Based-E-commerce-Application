import java.sql.SQLOutput;
import java.util.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        /*Car nexon = new Car(101L, "Nexon");
        Car nexon1 = new Car(101L, "Nexon");
        System.out.println(nexon.equals(nexon1));
        System.out.println(nexon.hashCode());
        System.out.println(nexon1.hashCode());*/
        List<Integer> numbers = Arrays.asList(
                45, 78, 120, 95, 150,
                23, 101, 89, 200, 67,
                99, 100, 110, 34, 250,
                12, 175, 85, 130, 56
        );
        List<Integer> list = numbers.stream().filter(num -> num > 100).toList();
        System.out.println(list);
        numbers.stream().reduce(Integer::sum).ifPresent(System.out::println);

        Map<Integer, String> entries = new HashMap<>();
        entries.put(1, "Java");
        entries.put(2, "Python");
        entries.put(3, null);
        entries.put(4, null);
        entries.put(null, "Java");
        System.out.println(entries);
        Son son = new Son("Abdul", 25L);
        System.out.println(son.getName());
        System.out.println(son.getAge());
//        System.out.println(father.father());
        son.son();
        son.father();

        String url = "jdbc:mysql://loclahost:3306/jdbc";
        String username = "root";
        String password = "root";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        }

    }
}

class Father {
    private String name;
    private Long age;
    public Father(String name, Long age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getAge() {
        return age;
    }

    public void setName(Long age) {
        this.age = age;
    }

    public void father() {
        System.out.println("fathers method");
    }

    static {
        System.out.println("Static method 1 in Father class");
    }
     static {
         System.out.println("Static method 2 in Father class");
     }

    {
        System.out.println("Non static block 1 in Father class");
    }
}

class Son extends Father {

    public Son(String name, Long age) {
        super(name, age);
    }

    public void son() {
        System.out.println("Son method");
    }

    static {
        System.out.println("Static method 1 in Son class");
    }
}