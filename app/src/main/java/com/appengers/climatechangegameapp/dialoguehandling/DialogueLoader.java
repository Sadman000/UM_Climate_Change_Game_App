package com.appengers.climatechangegameapp.dialoguehandling;
import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.appengers.climatechangegameapp.SpriteManager;

import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

/**
 * The DialogueLoader handles the loading of dialogue from json files, returning an array of Dialogue.
 * It is statically called
 *
 * @author Sadra
 */
public class DialogueLoader {

    private static AssetManager assetManager;

    public static void init(Context context)
    {
        assetManager = context.getApplicationContext().getAssets();
    }


    public static Bitmap getBackdropFromJson(String filename)
    {
        try {
            JSONObject jsonObject = new JSONObject(readJson(filename));
            String backdropFileName = jsonObject.getString("backdrop");
            if (backdropFileName.isEmpty()) {
                return null;
            } else {
                return SpriteManager.get("images/backdrops/" + backdropFileName);
            }

        } catch (JSONException e) {
            System.out.println("Failed to read file: " + filename);
            return null;
        }

    }

    // horribly written code, and I get a headache just looking at it, but it works without breaking (I think)
    public static Dialogue[] getDialogueFromJSON(String fileName)
    {
        ArrayList<Dialogue> dialogues = new ArrayList<>();

        try {
            JSONObject jsonObject = new JSONObject(readJson(fileName));
            JSONArray jsonDialogueArray = jsonObject.getJSONArray("dialogue");

            for (int i = 0; i < jsonDialogueArray.length(); i++)
            {
                JSONObject dialogue = jsonDialogueArray.getJSONObject(i);
                String character = dialogue.getString("character").toUpperCase();
                String text = dialogue.getString("text");
                String action = dialogue.getString("action").toUpperCase();
                JSONArray responsesJson = dialogue.getJSONArray("responses");
                Response[] responses = new Response[0];
                if (responsesJson.length() != 0){
                    responses = new Response[responsesJson.length()];
                    for (int j = 0; j < responsesJson.length(); j++)
                    {
                        JSONObject response = responsesJson.getJSONObject(j);
                        String responseText = response.getString("text");
                        String responseType = response.getString("responseType").toUpperCase();
                        // ignore 2nd nested response in reply for now
                        // maybe change null to an empty array. Will decide later
                        //JSONArray responseDialogueJson = response.getJSONArray("reply");
                        Dialogue[] responseReplyDialogue = null;
                        JSONArray responseReplyJSONArray = response.getJSONArray("reply");
                        if (responseReplyJSONArray.length() != 0){
                            responseReplyDialogue = new Dialogue[responseReplyJSONArray.length()];
                            for (int k = 0; k < responseReplyJSONArray.length(); k++)
                            {
                                JSONObject responseReplyDialogueObj = responseReplyJSONArray.getJSONObject(k);
                                responseReplyDialogue[k] = new Dialogue(
                                        Characters.valueOf(responseReplyDialogueObj.getString("character").toUpperCase()),
                                        responseReplyDialogueObj.getString("text"),
                                        CharacterActions.valueOf(responseReplyDialogueObj.getString("action").toUpperCase()),
                                        null
                                );
                            }
                        }

                        responses[j] = new Response(responseText, ResponseType.valueOf(responseType), responseReplyDialogue);
                    }
                }
                dialogues.add(new Dialogue(
                        Characters.valueOf(character),
                        text,
                        CharacterActions.valueOf(action),
                        responses
                ));
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        return dialogues.toArray(new Dialogue[0]);

    }

    // add a throws IO exception later maybe
    private static String readJson(String filename)
    {
        StringBuilder sb = new StringBuilder();
        try( BufferedReader br = new BufferedReader(new InputStreamReader(assetManager.open("dialogue/"+filename)))) {
            String line;
            while ((line = br.readLine()) != null){
                sb.append(line).append('\n');
            }
        } catch (IOException e){
            System.out.println("Failed to read JSON file: " + filename);
        }
        return sb.toString();
    }
}
