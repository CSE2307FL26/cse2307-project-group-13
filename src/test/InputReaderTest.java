package test;

import main.InputReader;

import static org.junit.Assert.assertEquals;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

public class InputReaderTest {

    private InputReader readerFor(String typed) {
        return new InputReader(new Scanner(typed));
    }

    @Test
    public void testReadIntegerSkipsLetters() {
        InputReader input = readerFor("abc\n7\n");
        assertEquals(7, input.readInteger("Number: "));
    }

    @Test
    public void testReadPositiveNumberSkipsNegativeAndLetters() {
        InputReader input = readerFor("-5\nten\n12.5\n");
        assertEquals(12.5, input.readPositiveNumber("Amount: "), 0.01);
    }

    @Test
    public void testReadSelectionSkipsOutOfRange() {
        InputReader input = readerFor("0\n9\n3\n");
        assertEquals(3, input.readSelection(5));
    }

    @Test
    public void testReadLineKeepsSpaces() {
        InputReader input = readerFor(" my password \n");
        assertEquals(" my password ", input.readLine("Password: "));
    }
}
