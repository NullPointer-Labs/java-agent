package lab;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Driver;

public class LayersTour {

    public static void main(String[] args) throws IOException {
        printMagic(Login.class);
        printLoader("java.lang.String", String.class);
        printLoader("java.sql.Driver", Driver.class);
        printLoader("lab.Login", Login.class);
        printChain(Login.class.getClassLoader());
        System.out.println("login with the right password: " + new Login().login("root", "admin123"));
        System.out.println("login with a wrong password:  " + new Login().login("root", "wrong"));
        System.out.println("greet(): " + new Greeter().greet());
    }

    private static void printMagic(Class<?> type) throws IOException {
        String resource = "/" + type.getName().replace('.', '/') + ".class";
        try (InputStream in = type.getResourceAsStream(resource)) {
            byte[] head = in.readNBytes(8);
            StringBuilder hex = new StringBuilder();
            for (byte b : head) {
                hex.append(String.format("%02x ", b));
            }
            System.out.println("first bytes of " + type.getSimpleName() + ".class: " + hex.toString().trim());
        }
    }

    private static void printLoader(String label, Class<?> type) {
        ClassLoader loader = type.getClassLoader();
        System.out.println(label + " -> " + (loader == null ? "bootstrap (null)" : loader.getName()));
    }

    private static void printChain(ClassLoader loader) {
        StringBuilder chain = new StringBuilder("chain:");
        while (loader != null) {
            chain.append(" ").append(loader.getName()).append(" ->");
            loader = loader.getParent();
        }
        chain.append(" bootstrap");
        System.out.println(chain);
    }
}