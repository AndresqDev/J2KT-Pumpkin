package review;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Account {
    private String name;
    private int age;
    private final String id;
    private int visits = 7;

    public Account(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public String getId() { return id; }
    public String getLabel() { return name + "#" + id; }

    public String describe() {
        return getName() + " " + getLabel() + " " + this.getAge();
    }

    public void rename(String name) {
        setName(name.trim());
        visits++;
    }

    class Visit {
        int next() { return visits + 1; }
        String owner() { return getName(); }
    }

    static int pairs(int n) {
        int total = 0;
        for (int i = 0, j = n; i < j; i += 2, j--) {
            total += i + j;
        }
        return total;
    }

    static int half(Object value) {
        if (!(value instanceof Integer number)) {
            return -1;
        }
        return number / 2;
    }

    static boolean isNumber(Object value) {
        return value instanceof Integer;
    }

    static int count(String... values) {
        return values.length;
    }

    static int safeDivide(int a, int b) {
        try {
            return a / b;
        } catch (ArithmeticException | IllegalStateException e) {
            return 0;
        }
    }

    static int ageOf(Object value) {
        Account account = (Account) value;
        return account.age + ((Account) value).getAge();
    }

    static List<String> upper(List<String> names) {
        return names.stream().map(String::toUpperCase).collect(Collectors.toList());
    }

    static String joined(List<String> names) {
        return names.stream().filter(n -> !n.isEmpty()).sorted().collect(Collectors.joining(", "));
    }

    static List<Integer> removeValue() {
        List<Integer> list = new ArrayList<>();
        list.add(5);
        list.add(1);
        list.add(9);
        list.remove(Integer.valueOf(1));
        list.remove(0);
        return list;
    }

    static int length(String maybe) {
        return maybe == null ? 0 : maybe.length();
    }

    static <T extends Comparable<T>> T max(List<T> items) {
        T best = null;
        for (T item : items) {
            if (best == null || item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }

    static String find(List<String> names, String prefix) {
        for (String name : names) {
            if (name.startsWith(prefix)) {
                return name;
            }
        }
        return null;
    }

    static int findLength(List<String> names) {
        return find(names, "a").length();
    }

    static String names(List<Account> accounts) {
        Function<Account, String> name = Account::getName;
        StringBuilder result = new StringBuilder();
        for (Account account : accounts) {
            account.setName(account.getName().trim());
            result.append(name.apply(account)).append(account.getLabel()).append(account.getId());
        }
        return result.toString();
    }

    static boolean sameBox(Integer a, Integer b) {
        return a == b;
    }

    static int skipOdd(int n) {
        int total = 0;
        for (int i = 0, j = n; i < j; i++, j--) {
            if (i % 2 == 1) {
                continue;
            }
            total += i;
        }
        return total;
    }

    static int grow(List<Integer> values) {
        int added = 0;
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) > 1 && added < 3) {
                values.add(values.get(i) - 1);
                added++;
            }
        }
        return values.size();
    }

    static String lookup(java.util.Map<String, String> values, String key) {
        String value = values.get(key);
        return value;
    }
}
