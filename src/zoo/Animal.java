package zoo;

public class Animal {
    private String name;
    private int age;

    public Animal(String name, int age) {
        this.name = name;
        this.age  = age;
    }

    // Getters
    public String getName() { return name; }
    public int getAge() { return age; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }

    public String makeSound() {
        return "the animal makes a sound";
    }

    public String getInfo() {
        return "Name: " + name + ", Age: " + age;
    }
}