package com.appengers.climatechangegameapp.dialoguehandling;

/**
 * During dialogue, sometimes the user will want to respond to the character. Each response will have a text
 * (the text shown in the button), a {@link ResponseType} which indicates whether the response was good, bad,
 * etc and an array of replies which are {@link Dialogue} objects.
 *
 * @author Sadra
 */
public class Response {
    private String text;
    private ResponseType responseType;
    private Dialogue[] reply;

    public Response(String text, ResponseType responseType, Dialogue[] reply){
        this.text = text;
        this.responseType = responseType;
        this.reply = reply;
    }

    public String getText() {
        return text;
    }

    public ResponseType getResponseType() {
        return responseType;
    }

    public Dialogue[] getReply() {
        return reply;
    }
}
