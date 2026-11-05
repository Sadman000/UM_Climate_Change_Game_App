package com.appengers.climatechangegameapp.utils;

public class ErrorTranslator {

    public static String translateErrorCode(String errorMessage) {

        String errorCode = errorMessage.split(" ")[0];

        switch (errorCode) {
            case "GOOGLE_SIGN_IN_FAILURE_INTEGRATION":
                return "Google sign in failed to merge your account. Please try again";
            case "GOOGLE_SIGN_IN_FAILURE_SADCAT":
            case "GOOGLE_SIGN_IN_NEW_ACCOUNT_FAILURE":
            case "GOOGLE_SIGN_IN_ANONYMOUS_FAILURE":
            case "GOOGLE_SIGN_IN_FAILURE_NULL_ACCOUNT":
                return "Google sign in failed. Please try again";
            default:
                return "Something went wrong!";
        }


    }

}
