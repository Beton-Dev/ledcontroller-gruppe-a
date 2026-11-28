package at.edu.c02.ledcontroller;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class Main {
    private static final long CLOCK_INTERVAL_SECONDS = 5;

    /**
     * This is the main program entry point. TODO: add new commands when implementing additional features.
     */
    public static void main(String[] args) throws IOException {
        LedController ledController = new LedControllerImpl(new ApiServiceImpl());

        String input = "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        while(!input.equalsIgnoreCase("exit"))
        {
            System.out.println("=== LED Controller ===");
            System.out.println("Enter 'demo' to send a demo request");
            System.out.println("Enter 'groupstatus' to show the status of all group LEDs");
            System.out.println("Enter 'status' to show the status of a single LED");
            System.out.println("Enter 'setled' to set a LED to a color and turn it on");
            System.out.println("Enter 'spinningled' to start a running light on the group LEDs");
            System.out.println("Enter 'spinningwheel' to spin the colors of the group LEDs");
            System.out.println("Enter 'clock' to show the current time on the group LEDs");
            System.out.println("Enter 'delete' to delete a LED");
            System.out.println("Enter 'exit' to exit the program");
            input = reader.readLine();
            if(input.equalsIgnoreCase("demo"))
            {
                ledController.demo();
            }
            else if(input.equalsIgnoreCase("groupstatus"))
            {
                for (JSONObject light : ledController.getGroupLeds()) {
                    printStatus(light);
                }
            }
            else if(input.equalsIgnoreCase("status"))
            {
                System.out.println("Please specify LED ID:");
                try {
                    printStatus(ledController.getLight(Integer.parseInt(reader.readLine().trim())));
                } catch (NumberFormatException e) {
                    System.out.println("Invalid LED ID, please enter a number.");
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }
            else if(input.equalsIgnoreCase("setled"))
            {
                try {
                    System.out.println("Please specify LED ID:");
                    int id = Integer.parseInt(reader.readLine().trim());
                    System.out.println("Please specify color:");
                    String color = reader.readLine().trim();
                    ledController.setLed(id, color);
                    printStatus(ledController.getLight(id));
                } catch (NumberFormatException e) {
                    System.out.println("Invalid LED ID, please enter a number.");
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }
            else if(input.equalsIgnoreCase("spinningled"))
            {
                try {
                    System.out.println("Please specify color:");
                    String color = reader.readLine().trim();
                    System.out.println("Please specify number of turns:");
                    int turns = Integer.parseInt(reader.readLine().trim());
                    ledController.spinningLed(color, turns);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number of turns, please enter a number.");
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Spinning LED was interrupted.");
                }
            }
            else if(input.equalsIgnoreCase("spinningwheel"))
            {
                spinningWheelCommand(reader, ledController, System.out);
            }
            else if(input.equalsIgnoreCase("clock"))
            {
                clockCommand(reader, ledController, System.out, LocalDateTime::now);
            }
            else if(input.equalsIgnoreCase("delete"))
            {
                deleteCommand(reader, ledController, System.out);
            }
        }
    }

    /**
     * Handles the `spinningwheel` command: asks for the number of steps and starts the spinning wheel effect.
     */
    static void spinningWheelCommand(BufferedReader reader, LedController ledController, PrintStream out) throws IOException
    {
        out.println("How many steps?");
        int steps;
        try {
            steps = Integer.parseInt(reader.readLine().trim());
        } catch (NumberFormatException e) {
            out.println("Invalid number of steps, please enter a number.");
            return;
        }
        out.println("Starting SpinningWheel effect...");
        try {
            ledController.spinningWheel(steps);
        } catch (IOException e) {
            out.println(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            out.println("Spinning wheel was interrupted.");
        }
    }

    /**
     * Handles the `clock` command: shows the current time on the group LEDs right away and then every 5 seconds,
     * until Enter is pressed.
     */
    static void clockCommand(BufferedReader reader, LedController ledController, PrintStream out,
                             Supplier<LocalDateTime> now) throws IOException
    {
        out.println("Showing the time on the LEDs, updated every 5 seconds. Press Enter to stop.");
        if (!showTime(ledController, out, now)) {
            return;
        }
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        try {
            scheduler.scheduleAtFixedRate(() -> showTime(ledController, out, now),
                    CLOCK_INTERVAL_SECONDS, CLOCK_INTERVAL_SECONDS, TimeUnit.SECONDS);
            reader.readLine();
        } finally {
            scheduler.shutdownNow();
        }
        out.println("Clock stopped.");
    }

    private static boolean showTime(LedController ledController, PrintStream out, Supplier<LocalDateTime> now)
    {
        try {
            ledController.showTime(now.get());
            return true;
        } catch (IOException e) {
            out.println(e.getMessage());
            return false;
        }
    }

    /**
     * Handles the `delete` command: asks for the LED ID and deletes that LED.
     */
    static void deleteCommand(BufferedReader reader, LedController ledController, PrintStream out) throws IOException
    {
        out.println("Please specify LED ID:");
        int id;
        try {
            id = Integer.parseInt(reader.readLine().trim());
        } catch (NumberFormatException e) {
            out.println("Invalid LED ID, please enter a number.");
            return;
        }
        try {
            ledController.deleteLed(id);
            out.println("LED " + id + " deleted.");
        } catch (IOException e) {
            out.println(e.getMessage());
        }
    }

    private static void printStatus(JSONObject light)
    {
        String state = light.getBoolean("on") ? "on" : "off";
        System.out.println("LED " + light.getInt("id") + " is currently " + state + ". Color: " + light.getString("color"));
    }
}
