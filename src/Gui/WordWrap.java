/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Krishna
 */
public class WordWrap {

    public static void main(String[] args) {
        String string = "Comments, notes or other information about the packages will print here. Your comments go here.";

        List<String> list = wrapLine(string, 25);

        for (String str : list)
            System.out.println(str);
    }

    /**
     * Wrap your string.
     * @param line - String line which need to be wrapped.
     * @param wrapLength - Wrapping threshold. Must be greater than 1.
     * @return
     */
    public static List<String> wrapLine(String line, int wrapLength) {
        List<String> resultList = new ArrayList<String>();

        if (line == null || line.length() == 0) {
            resultList.add("");
            return resultList;
        }
        if (line.length() <= wrapLength) {
            resultList.add(line);
            return resultList;
        }

        String[] words = line.split(" ");

        for (String word : words) {
            if (resultList.isEmpty()) {
                addNewWord(resultList, word, wrapLength);
            } else {
                String lastLine = resultList.get(resultList.size() - 1);

                if (lastLine.length() + word.length() < wrapLength) {
                    lastLine = lastLine + word + " ";
                    resultList.set(resultList.size() - 1, lastLine);
                } else if (lastLine.length() + word.length() == wrapLength) {
                    lastLine = lastLine + word;
                    resultList.set(resultList.size() - 1, lastLine);
                } else {
                    if (isThereMuchSpace(lastLine, wrapLength)) {
                        breakLongWord(resultList, word, wrapLength, lastLine.length());
                    } else {
                        addNewWord(resultList, word, wrapLength);
                    }
                }
            }
        }

        return resultList;
    }

    private static void addNewWord(List<String> resultList, String word, int wrapLength) {
        if (word.length() < wrapLength) {
            resultList.add(word + " ");
        } else if (word.length() == wrapLength) {
            resultList.add(word);
        } else {
            breakLongWord(resultList, word, wrapLength, 0);
        }
    }

    private static void breakLongWord(List<String> resultList, String word, int wrapLength, int offset) {
        String part = word.substring(0, (wrapLength - offset) - 1);
        if (offset > 1) {
            String lastLine = resultList.get(resultList.size() - 1);
            lastLine = lastLine + part + "-";
            resultList.set(resultList.size() - 1, lastLine);
        } else {
            resultList.add(part + "-");
        }

        String nextPart = word.substring((wrapLength - offset) - 1, word.length());
        if (nextPart.length() > wrapLength)
            breakLongWord(resultList, nextPart, wrapLength, 0);
        else if (nextPart.length() == wrapLength)
            resultList.add(nextPart);
        else
            resultList.add(nextPart + " ");
    }

    private static boolean isThereMuchSpace(String line, double lineLength) {
        double expectedPercent = (lineLength * 65) / 100;
        return line.length() <= expectedPercent;
    }
}
