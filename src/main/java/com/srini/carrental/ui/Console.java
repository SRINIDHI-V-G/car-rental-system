package com.srini.carrental.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public final class Console implements AutoCloseable {
    private final Scanner scanner = new Scanner(System.in);

    public String read(String prompt) { System.out.print(prompt); return scanner.nextLine().trim(); }
    public int readInt(String prompt) { return Integer.parseInt(read(prompt)); }
    public long readLong(String prompt) { return Long.parseLong(read(prompt)); }
    public BigDecimal readMoney(String prompt) { return new BigDecimal(read(prompt)); }
    public LocalDate readDate(String prompt) { return LocalDate.parse(read(prompt)); }
    public void message(String message) { System.out.println(message); }
    public void printRows(Iterable<String> rows) { for (String row : rows) System.out.println(row); }
    public void printInputError(Exception exception) {
        if (exception instanceof NumberFormatException || exception instanceof DateTimeParseException) message("Enter a valid value in the requested format.");
        else message(exception.getMessage() == null ? "Operation failed." : exception.getMessage());
    }
    @Override public void close() { scanner.close(); }
}
