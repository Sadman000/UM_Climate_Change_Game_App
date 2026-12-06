package com.appengers.climatechangegameapp.utils;

public class ErrorTranslator {

    public static String translateErrorCode(String errorMessage) {
        if (errorMessage == null || errorMessage.trim().isEmpty()) {
            return "Something went wrong!";
        }

        String errorCode = errorMessage.split(" ")[0];

        switch (errorCode) {
            case "GOOGLE_SIGN_IN_FAILURE_INTEGRATION":
                return "This Google account already exists. Choose whether to merge or replace local data.";
            case "GOOGLE_SIGN_IN_FAILURE_SADCAT":
            case "GOOGLE_SIGN_IN_NEW_ACCOUNT_FAILURE":
            case "GOOGLE_SIGN_IN_FAILURE_NEW_ACCOUNT":
            case "GOOGLE_SIGN_IN_ANONYMOUS_FAILURE":
            case "GOOGLE_SIGN_IN_FAILURE_NULL_ACCOUNT":
                return "Google sign in failed. Please try again";
            default:
                return "Something went wrong!";
        }
    }
}
