import javafx.application.Application;
import javafx.stage.Stage;


public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Hello World!");
        primaryStage.show();
    }

    public static void main(String[] args) {
        // Simply delegates to the JavaFX Application class
        javafx.application.Application.launch(App.class, args);
    }
}

/**
 * The name of the encapsulating class must match the name of the file.
 */

class Loops {


    /********************************************************************
     *  Uses nested for loops to check whether each number less than 10000
     *  is perfect (i.e. whether the sum of its factors equals the number
     *  itself).
     *******************************************************************/
    public static void findPerfectNumbers() {


        for(int number = 1; number < 10000; number++) {

            int sum = 0;

            for(int i = 1; i < number; i++) {
                if(number % i == 0) {
                    sum += i;
                }
            }
            if(sum == number) {
                System.out.println(number + " is a perfect number!");
            }
        }
    }

    /**
     *
     */
    public static void main(String[] args) {

        /************************************************
         * Customizable integer for loop
         ************************************************/
        int min = 3;
        int max = 10;
        int increment = 2;
        for(int i = min; i < max; i += increment) {
            System.out.println(i);
        }

        /************************************************
         * Prints out all the integer factors of 72
         ************************************************/
        for(int i = 1; i < 72; i++) {

            if(72 % i == 0) {
                System.out.println( i + " divides 72 divides evenly");
            }
        }


        /************************************************
         * Calculates the sum of all the factors of 72
         ************************************************/
        int sum = 0;
        for(int i = 1; i < 72; i++) {
            if(72 % i == 0) {
                sum += i;
            }
        }
        System.out.println("\nsum +\n");


                /************************************************
                 * Example of a nested for loop. Prints out a Battleship™ board
                 ************************************************/
        for(char j = 'A'; j <= 'J'; j++) {
            for(int i = 1; i < 10; i++) {
                System.out.print(j + "" + i + "  ");
            }
            System.out.println();
        }


        findPerfectNumbers();
    }
}
