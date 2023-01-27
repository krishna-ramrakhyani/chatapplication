/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Validation;

import java.util.regex.*;
/**
 *
 * @author Krishna
 */
public class ValidateEmail {
    public static boolean validateEmailId(String input){
            String emailPatternString = "^[-A-Za-z]+([\\._A-Za-z0-9-\\+]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z0-9]{2,})$";
            Pattern emailPattern = Pattern.compile(emailPatternString);
            Matcher emailMatcher = emailPattern.matcher(input);
            if(emailMatcher.matches()){
                    return true;
            }else{
                    return false;
            }
    }
}
