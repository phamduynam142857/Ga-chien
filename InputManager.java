//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package userinterface;

public class InputManager {
    public InputManager() {
    }

    public void processKeyPressed(int KeyCode) {
        switch (KeyCode) {
            case 10 -> System.out.println("You pressed enter");
            case 32 -> System.out.println("You pressed space");
            case 37 -> System.out.println("You pressed left");
            case 38 -> System.out.println("You pressed up");
            case 39 -> System.out.println("You pressed right");
            case 40 -> System.out.println("You pressed down");
            case 65 -> System.out.println("You pressed A");
        }

    }

    public void processKeyReleased(int KeyCode) {
        switch (KeyCode) {
            case 10 -> System.out.println("You released enter");
            case 32 -> System.out.println("You released space");
            case 37 -> System.out.println("You released left");
            case 38 -> System.out.println("You realesed up");
            case 39 -> System.out.println("You released right");
            case 40 -> System.out.println("You released down");
            case 65 -> System.out.println("You released A");
        }

    }
}
