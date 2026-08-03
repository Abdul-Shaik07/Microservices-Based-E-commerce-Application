package com.java.core;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Practice {
    public static void main(String[] args) {

        /*int num = 108;
        int temp = num;
        int rev = 0;
        int digit = 0;
        while(num > 0) {
            digit = num % 10;
            rev = digit + 10 * rev;
            num = num / 10;
        }
        if(rev == temp) {
            System.out.println(temp +" is a palindrome");
        } else {
            System.out.println(temp +" is not a palindrome");
        }


        System.out.println(rev);
*/

//        StringBuilder abdul = new StringBuilder("Abdul");
//        System.out.println(abdul.reverse());
        String name = "madam";
        System.out.println(name.hashCode());
        name = name.toLowerCase();
        String temp = name;
        System.out.println(name.hashCode());
        String rev = "";
        for(int i=name.length()-1;i>=0;i--) {
            rev = rev + name.charAt(i);
        }
        if(rev.equals(temp)) {
            System.out.println(temp + " is a palindrome");
        } else {
            System.out.println(temp + " is not a palindrome");
        }
        System.out.println(rev);
        
        /*List<Integer> list = Arrays.asList(10, 15, 20, 25, 30, 35);
        List<Integer> evenNumbers = list.stream().filter(even -> even % 2 == 0).toList();
        System.out.println(evenNumbers);*/

       /* List<Integer> list = Arrays.asList(10, 15, 20, 25, 30, 35);
        List<Integer> evenNumbers = new ArrayList<>();
        for(Integer numbers : list) {
            if(numbers % 2 == 0) {
                evenNumbers.add(numbers);
            }
        }
        System.out.println(evenNumbers);*/


        /*List<String> list = Arrays.asList("Abdul", "John", "Alex", "David", "Anil");
        List<String> a = list.stream().filter(name -> name.startsWith("A")).toList();
        List<String> list1 = list.stream().map(String::toUpperCase).toList();
        System.out.println(list1);*/
        /*List<String> list = Arrays.asList("Abdul", "John", "Alex", "David", "Anil");
        List<String> objects = new ArrayList<>();
        for(String names : list) {
            if(names.startsWith("A")) {
                objects.add(names);
            }
        }
        System.out.println(objects);*/

/*        List<Integer> list = Arrays.asList(10, 20, 55, 65, 75);
        long count = list.stream().filter(num -> num > 50).count();
        System.out.println(count);*/

        /*List<Integer> list = Arrays.asList(10, 20, 55, 65, 75);
        long count = 0;
        for(Integer numbers: list) {
            if(numbers > 50) {
                count ++;
            }
        }
        System.out.println(count);*/


        /*List<Integer> list1 = Arrays.asList(10, 20, 35, 40, 50);
        list1.stream().filter(num -> num > 30).findFirst().ifPresent(System.out::println);*/

        /*List<Integer> list = Arrays.asList(10, 20, 35, 40, 50);
        List<Integer> findFirst = new ArrayList<>();
        for (Integer numbers: list) {
            if (numbers > 30) {
                findFirst.add(numbers);
            }
        }
        System.out.println(findFirst.get(0));*/

        /*List<Integer> list = Arrays.asList(1, 2, 3, 2, 4, 5, 1);
        Set<Integer> seen = new HashSet<>();
        List<Integer> list1 = list.stream().filter(seen::add).distinct().toList();
        System.out.println(list1);*/

        List<Employee> employeeList = new ArrayList<>();
        employeeList.add(new Employee(1, "Abdul", 34123.32, 25, 'M', "Accountant"));
        employeeList.add(new Employee(2, "Anum", 29431.32, 28, 'M',"Clerk"));
        employeeList.add(new Employee(3, "Sammy", 15434.12, 25, 'M', "Salesman"));
        employeeList.add(new Employee(4, "aedi", 37812.43, 25, 'F', "Clerk"));
        employeeList.add(new Employee(5, "Ruturaj", 84123.32, 28, 'M', "Accountant"));

//        Map<Integer, String> collect = employeeList.stream().collect(Collectors.toMap(Employee::getId, Employee::getName));
//        System.out.println(collect);

        /*Map<Integer, Long> collect = employeeList.stream().collect(Collectors.groupingBy(Employee::getAge, Collectors.counting()));
        System.out.println(collect);*/

        /*Map<String, Double> collect = employeeList.stream()
                .collect(Collectors.groupingBy(Employee::getDept, Collectors.averagingDouble(Employee::getSal)));
        System.out.println(collect);*/

        /*List<Employee> list = employeeList.stream()
                .distinct()
                .sorted(Comparator.comparing(Employee::getSal).reversed())
                .limit(3)
                .toList();
        System.out.println(list);*/

        /*Set<Integer> seen = new HashSet<>();

        Set<Integer> collect = employeeList.stream().map(Employee::getAge).filter(dup -> !seen.add(dup)).collect(Collectors.toSet());
        System.out.println(collect);*/

        /*Map<String, Double> collect = employeeList.stream()
                                               .collect(Collectors.groupingBy(Employee::getDept, Collectors.averagingDouble(Employee::getSal)));
        System.out.println(collect);*/

        /*Map<String, Long> collect = employeeList.stream()
                                            .collect(Collectors.groupingBy(Employee::getDept, Collectors.counting()));
        System.out.println(collect);*/

        /*Map<String, Optional<Employee>> collect = employeeList.stream()
                                                            .collect(Collectors.groupingBy(Employee::getDept, Collectors.maxBy(Comparator.comparing(Employee::getSal))));
        System.out.println(collect);*/

        /*employeeList.stream()
                .sorted(Comparator.comparing(Employee::getSal).reversed())
                .skip(1)
                .findFirst()
                .ifPresent(System.out::println);*/


        /*String collect = employeeList.stream()
                                    .map(Employee::getName)
                                    .collect(Collectors.joining(", "));
        System.out.println(collect);*/

        /*Map<Integer, Employee> collect = employeeList.stream()
                                                    .collect(Collectors.toMap(Employee::getId, employee -> employee));
        System.out.println(collect);*/

        /*Map<Boolean, List<Employee>> collect = employeeList.stream()
                                                            .collect(Collectors.partitioningBy(sal -> sal.getSal() > 50000));
        System.out.println(collect.get(true));
        System.out.println(collect.get(false));*/

        /*List<Employee> list = employeeList.stream()
                                         .sorted(Comparator.comparing(Employee::getSal))
                                         .limit(3)
                                         .toList();
        System.out.println(list);*/

        /*List<Employee> list = employeeList.stream()
                                          .sorted(Comparator.comparing(Employee::getSal).reversed())
                                          .limit(3)
                                          .toList();
        System.out.println(list);*/

        /*List<String> list = employeeList.stream()
                                        .map(Employee::getName)
                                        .toList();
        System.out.println(list);*/

        /*employeeList.stream()
                    .sorted(Comparator.comparing(Employee::getSal).reversed())
                        .skip(1)
                        .findFirst().ifPresent(System.out::println);*/

        /*List<Employee> list = employeeList.stream()
                                        .sorted(Comparator.comparing(Employee::getSal).reversed())
                                        .toList();
        System.out.println(list);*/

        /*List<Employee> list = employeeList.stream()
                                        .filter(sal -> sal.getSal() > 50000)
                                        .toList();
        System.out.println(list);*/

        /*Map<String, List<Employee>> collect = employeeList.stream()
                                                        .collect(Collectors.groupingBy(Employee::getDept));
        System.out.println(collect);*/

        /*Map<String, Double> collect = employeeList.stream().collect(Collectors.groupingBy(Employee::getDept, Collectors.averagingDouble(Employee::getSal)));
        System.out.println(collect);*/

//        Map<String, Optional<Employee>> collect = employeeList.stream().collect(Collectors.groupingBy(Employee::getDept, Collectors.maxBy(Comparator.comparing(Employee::getSal))));
//        System.out.println(collect);

//        employeeList.stream().max(Comparator.comparing(Employee::getSal)).ifPresent(System.out::println);

//        Map<String, Long> collect = employeeList.stream().collect(Collectors.groupingBy(Employee::getDept, Collectors.counting()));
//        System.out.println(collect);

        /*List<Employee> accountant = employeeList.stream().filter(emp -> emp.getDept().equals("Accountant")).toList();
        System.out.println(accountant);*/

        /*List<Employee> list = employeeList.stream().sorted(Comparator.comparing(Employee::getSal).reversed()).toList();
        System.out.println(list);*/

        /*List<Integer> list = Arrays.asList(10, 5, 70, 30, 100);
        list.stream().reduce(Integer::min).ifPresent(System.out::println);*/

        /*List<Integer> list = Arrays.asList(10, 20, 50, 70, 90);
        list.stream().distinct().sorted(Comparator.reverseOrder()).skip(1).findFirst().ifPresent(System.out::println);*/

        /*List<Integer> list = Arrays.asList(10, 20, 50, 70, 90);
        list.stream().distinct().sorted().skip(1).findFirst().ifPresent(System.out::println);*/

        /*List<Integer> list = Arrays.asList(10, 20, 30, 40);
        list.stream().reduce(Integer::sum).ifPresent(System.out::println);*/

        /*List<Integer> list = Arrays.asList(10, 20, 30, 40);
        Double collect = list.stream().collect(Collectors.averagingInt(Integer::intValue));
        System.out.println(collect);*/

        /* String message = "programming";
        Map<Character, Integer> charCounts = new HashMap<>();
        for (char c: message.toCharArray()) {
            Integer orDefault = charCounts.getOrDefault(c, 0);
            charCounts.put(c, orDefault+1);
        }
        System.out.println(charCounts); */

        /*List<Integer> list = Arrays.asList(1, 2, 3, 2, 4, 5, 1);
        Set<Integer> seen = new HashSet<>();
        List<Integer> list1 = list.stream().filter(dup -> !seen.add(dup)).toList();
        System.out.println(list1);*/

        /*String str = "programming";
        String replace = str.replace("r", "t");
        System.out.println(replace);*/

       /* List<String> list = Arrays.asList("Java", "Microservices", "Python");
        list.stream().max(Comparator.comparing(String::length)).ifPresent(System.out::println);*/




    }
}

