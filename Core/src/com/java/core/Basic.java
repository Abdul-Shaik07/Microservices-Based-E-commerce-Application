package com.java.core;

import java.sql.SQLOutput;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Basic {

    public static void main(String[] args) {
//        List list = Arrays.asList(1, null, "Abdul", 4);
//        List items = new ArrayList<>();
//        boolean b = items.addAll(list);
//        if (b) {
//            for (Object o : items) {
//                System.out.println(o);
//            }
//        }

//        Scanner scanner = new Scanner(System.in);

        // List<Integer> list = Arrays.asList(11, 18, 20, 24, 85, 66, 13);
        

//        List<String> list1 = items.stream().map(String::valueOf).toList();
//        List<String> list2 = list1.stream().filter(l -> l.startsWith("1")).toList();
//        System.out.println(list2);
//        List<Integer> list1 = list.stream().filter(i -> String.valueOf(i).startsWith("1")).toList();
//        System.out.println(list1);


        List<Employee> employeeList = new ArrayList<>();
        employeeList.add(new Employee(1, "Abdul", 34123.32, 25, 'M', "Accountant"));
        employeeList.add(new Employee(2, "Anum", 29431.32, 23, 'M',"Clerk"));
        employeeList.add(new Employee(3, "Sammy", 15434.12, 26, 'M', "Salesman"));
        employeeList.add(new Employee(4, "aedi", 37812.43, 21, 'F', "Clerk"));
        employeeList.add(new Employee(5, "Ruturaj", 84123.32, 29, 'M', "Accountant"));

        for(Employee employee : employeeList) {
            System.out.println(employee.hashCode());
        }

        //Optional<Integer> reduce = employeeList.stream().map(Employee::getAge).reduce(Integer::sum);
       /* int sum = 0;
        for(Employee employee : employeeList) {
            if(employee.getAge() != null) {
                sum += employee.getAge();
            }
        }
        System.out.print("Sum of all the age is: " +sum);*/

//        Map<String, Optional<Employee>> collect = employeeList.stream().collect(Collectors.groupingBy(Employee::getDept, Collectors.minBy(Comparator.comparing(Employee::getSal))));
//        System.out.println(collect);

//        Map<String, List<Employee>> collect = employeeList.stream().collect(Collectors.groupingBy(Employee::getDept));
//        System.out.println(collect);

//        Map<String, Long> collect = employeeList.stream().collect(Collectors.groupingBy(Employee::getDept, Collectors.counting()));
//        System.out.println(collect);

//        List<String> list = employeeList.stream().map(Employee::getName).filter(name -> name.startsWith("A") || name.startsWith("E")
//                || name.startsWith("I") || name.startsWith("O") || name.startsWith("U") || name.startsWith("a") ||
//                name.startsWith("e") || name.startsWith("i") || name.startsWith("o") || name.startsWith("u")).toList();
//        System.out.println(list);

//        for(Employee employee : employeeList) {
//            if(employee.getName() != null) {
//                if(employee.getName().startsWith("A") || employee.getName().startsWith("E") ||
//                   employee.getName().startsWith("I") || employee.getName().startsWith("O") ||
//                   employee.getName().startsWith("U") || employee.getName().startsWith("a") ||
//                   employee.getName().startsWith("e") || employee.getName().startsWith("i") ||
//                   employee.getName().startsWith("o") || employee.getName().startsWith("u")) {
//                    System.out.println("Name with a or A: " +employee.getName());
//                }
//            }
//        }


//        for(Employee employee : employeeList) {
//            if(employee.getDept().equals("Accountant")) {
//
//            }
//        }

//        employeeList.stream().collect(Collectors.groupingBy(Employee::getDept), Collectors.maxBy(Comparator.comparing(Employee::getSal)))
//        employeeList.stream().max(Collectors.groupingBy(Employee::getDept, Comparator.comparing(Employee::getSal))).ifPresent(System.out::println);


//        int maleCount = 0;
//        int femaleCount = 0;
//        double maleAverageSalary = 0.0;
//        double femaleAverageSalary = 0.0;
//        for(Employee e : employeeList) {
//            if(e.getDept().equalsIgnoreCase("clerk")) {
//                if(e.getGender() == 'M') {
//                    maleCount ++;
//
//                } else if (e.getGender() == 'F') {
//                    femaleCount ++;
//
//                }
//
//            } else if (e.getDept().equalsIgnoreCase("accountant")) {
//                if(e.getGender() == 'M') {
//                    maleCount ++;
//
//                } else if (e.getGender() == 'F') {
//                    femaleCount ++;
//
//                }
//            } else if (e.getDept().equalsIgnoreCase("salesman")) {
//                if(e.getGender() == 'M') {
//                    maleCount ++;
//
//                } else if (e.getGender() == 'F') {
//                    femaleCount ++;
//
//                }
//            }
//
//            if(e.getGender() == 'M') {
////                maleCount ++;
//                maleAverageSalary += e.getSal();
//                 // maleAverageSalary = employeeList.stream().mapToDouble(Employee::getSal).average().orElse(0.0);
//            } else if (e.getGender() == 'F') {
////                femaleCount ++;
//                femaleAverageSalary += e.getSal();
//            }
//
//
//
//            System.out.println(e);
//
//        }
//
//        System.out.println("Count of males employees: " +maleCount);
//        System.out.println("Count of females employees: " +femaleCount);
//        System.out.println("Male Average Salary: " +maleAverageSalary/maleCount);
//        System.out.println("Female Average Salary: " +femaleAverageSalary/femaleCount);




//        System.out.println(employeeList);


//        int length = 3;
//        for(int i=1; i<=length; i++) {
//            System.out.println("Please Enter the employee details: ");
//            System.out.println("-----------------------------------");
//            System.out.print("Please Enter the employee id: ");
//            int id = scanner.nextInt();
//            System.out.print("Please Enter the employee name: ");
//            String name = scanner.next();
//            System.out.print("Please Enter the employee sal: ");
//            Double sal = scanner.nextDouble();
//
//            items.add(new Employee(id, name, sal));
//        }
//
//        items.sort(Comparator.comparing(Employee::getSal).reversed());
//        items.stream().filter(sal -> sal.getSal() > 5671.21).toList();
        // System.out.println("Sort method");
        // System.out.println(items);



//        System.out.println("\nSorted Employees By Salary:");
//
//        for (Object employee : items) {
//
//            System.out.println(employee);
//        }

        // scanner.close();


//        List<Integer> list = Arrays.asList(11, 18, 20, 24, 85, 66, 13);
//        // using streams
//        list.stream().filter(even -> even % 2 == 0).reduce(Integer::sum).ifPresent(System.out::println);
//        list.stream().filter(odd -> odd % 2 != 0).reduce(Integer::sum).ifPresent(System.out::println );
//
//        // normal
//        int evenSum = 0;
//        int oddSum = 0;
//        for (Integer items : list) {
//            if(items % 2 == 0) {
//                evenSum += items;
//            } else {
//                oddSum += items;
//            }
//        }
//        System.out.println(evenSum);
//        System.out.println(oddSum);

//        List<Integer> list = Arrays.asList(11, 18, 20, 24, 11, 85, 66, 13, 11, 20, 24, 13);
//        Set<Integer> seen = new HashSet<>();
//        List<Integer> list1 = list.stream().filter(dup -> !seen.add(dup)).distinct().toList();
//        System.out.println(list1);

//        Integer[] arr1 = {3,2,5,7};
//        Integer[] arr2 = {2,3,5,7};
//        Arrays.sort(arr1);
//        Arrays.sort(arr2);
//        if(Arrays.equals(arr1, arr2)) {
//            System.out.println("same");
//        } else {
//            System.out.println("not same");
//        }

        // remove the occurrence of string
        // String str = "Shaik Abdul";

//        String lower = str.substring(0, length).toLowerCase();
//        String upperCase = str.substring(length).toUpperCase();
//        System.out.print(lower);
//        System.out.println(upperCase);
//        System.out.println(str.length()/2);

//        String target = "a";
//        str = str.toLowerCase();
//        System.out.println(str.length());
//        System.out.println(str.replace("a", ""));

    }
}


class Employee  {
    private Integer id;
    private String name;
    private Double sal;
    private Integer age;
    private Character gender;
    private String dept;

    public Employee() {
    }

    public Employee(Integer id, String name, Double sal, Integer age, Character gender, String dept) {
        this.id = id;
        this.name = name;
        this.sal = sal;
        this.age = age;
        this.gender = gender;
        this.dept = dept;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getSal() {
        return sal;
    }

    public void setSal(Double sal) {
        this.sal = sal;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Character getGender() {
        return gender;
    }

    public void setGender(Character gender) {
        this.gender = gender;
    }

    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return Objects.equals(id, employee.id) &&
                Objects.equals(name, employee.name) &&
                Objects.equals(sal, employee.sal) &&
                Objects.equals(age, employee.age) &&
                Objects.equals(gender, employee.gender) &&
                Objects.equals(dept, employee.dept);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, sal, age, gender, dept);
    }

    @Override
    public String toString() {
        return "Employee{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", sal=" + sal +
                ", age=" + age +
                ", gender=" + gender +
                ", dept='" + dept + '\'' +
                '}';
    }

    //
//    @Override
//    public int compareTo(Employee o) {
//        return this.sal.compareTo(o.sal);
//    }
}
