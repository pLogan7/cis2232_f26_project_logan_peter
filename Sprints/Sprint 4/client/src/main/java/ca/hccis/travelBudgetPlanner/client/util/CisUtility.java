package ca.hccis.travelBudgetPlanner.client.util;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * Has some useful methods to be used in our programs.
 * <p>
 * Revised so that every console input method keeps asking until the user gives a
 * usable value (previously a typo such as "abc" threw a NumberFormatException and
 * ended the program).
 *
 * @author Peter Logan (based on the CIS2232 class utility by bjmaclean)
 * @since 2026-10-04
 */
public class CisUtility {

    private static final Scanner input = new Scanner(System.in);

    /**
     * Return the default currency String value of the double passed in as a parameter.
     *
     * @param inputDouble double to be formatted
     * @return String in default currency format
     */
    public static String toCurrency(double inputDouble) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance();
        return formatter.format(inputDouble);
    }

    /**
     * Get input from the user using the console.
     *
     * @param prompt Prompt for the user
     * @return String entered by the user
     */
    public static String getInputString(String prompt) {
        System.out.print(prompt + " --> ");
        return input.nextLine();
    }

    /**
     * Get input from the user using the console. The (trimmed) text must be between
     * minLength and maxLength characters long, otherwise the user is asked again.
     *
     * @param prompt    Prompt for the user
     * @param minLength Minimum length of string
     * @param maxLength Maximum length of string
     * @return String entered by the user (trimmed)
     */
    public static String getInputString(String prompt, int minLength, int maxLength) {
        String output = getInputString(prompt + " (" + minLength + " to " + maxLength + " characters)").trim();

        while (output.length() < minLength || output.length() > maxLength) {
            System.out.println("Invalid length. Please enter " + minLength + " to " + maxLength + " characters.");
            output = getInputString(prompt).trim();
        }
        return output;
    }

    /**
     * Get a double from the user using the console. Asks again until a valid number is entered.
     *
     * @param prompt Prompt for the user
     * @return The double entered by the user
     */
    public static double getInputDouble(String prompt) {
        while (true) {
            String inputString = getInputString(prompt).trim();
            try {
                double output = Double.parseDouble(inputString);
                if (Double.isNaN(output) || Double.isInfinite(output)) {
                    throw new NumberFormatException("not a finite number");
                }
                return output;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    /**
     * Get a double within an inclusive range from the user using the console.
     *
     * @param prompt Prompt for the user
     * @param min    smallest accepted value
     * @param max    largest accepted value
     * @return The double entered by the user
     */
    public static double getInputDouble(String prompt, double min, double max) {
        while (true) {
            double output = getInputDouble(prompt);
            if (output >= min && output <= max) {
                return output;
            }
            System.out.println("Please enter a value between " + min + " and " + max + ".");
        }
    }

    /**
     * Get an int from the user using the console. Asks again until a valid whole number is entered.
     *
     * @param prompt Prompt for the user
     * @return The int entered by the user
     */
    public static int getInputInt(String prompt) {
        while (true) {
            String inputString = getInputString(prompt).trim();
            try {
                return Integer.parseInt(inputString);
            } catch (NumberFormatException e) {
                System.out.println("Invalid whole number. Please try again.");
            }
        }
    }

    /**
     * Get an int within an inclusive range from the user using the console.
     *
     * @param prompt Prompt for the user
     * @param min    smallest accepted value
     * @param max    largest accepted value
     * @return The int entered by the user
     */
    public static int getInputInt(String prompt, int min, int max) {
        while (true) {
            int output = getInputInt(prompt);
            if (output >= min && output <= max) {
                return output;
            }
            System.out.println("Please enter a whole number between " + min + " and " + max + ".");
        }
    }

    /**
     * Get a yes/no answer from the user using the console. Accepts y, yes, n or no
     * (any case) and asks again for anything else.
     *
     * @param prompt Prompt for the user
     * @return true for yes, false for no
     */
    public static boolean getInputBoolean(String prompt) {
        while (true) {
            String inputString = getInputString(prompt + " (y/n)").trim();
            if (inputString.equalsIgnoreCase("y") || inputString.equalsIgnoreCase("yes")) {
                return true;
            }
            if (inputString.equalsIgnoreCase("n") || inputString.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    /**
     * Provide today's date in the specified format.
     *
     * @param format Date format desired
     * @return Today's date in specified format
     */
    public static String getTodayString(String format) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(format);
        return dtf.format(LocalDateTime.now());
    }
}
