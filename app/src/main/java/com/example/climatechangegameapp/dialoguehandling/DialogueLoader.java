package com.example.climatechangegameapp.dialoguehandling;
import android.content.Context;
import android.content.res.AssetManager;

import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class DialogueLoader {

    private static AssetManager assetManager;

    public static void init(Context context)
    {
        assetManager = context.getApplicationContext().getAssets();
    }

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
                        Dialogue[] responseDialogue = null;
                        responses[j] = new Response(responseText, ResponseType.valueOf(responseType), null);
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

    // add a throws IO exception later
    private static String readJson(String filename)
    {
        StringBuilder sb = new StringBuilder();
        try( BufferedReader br = new BufferedReader(new InputStreamReader(assetManager.open(filename)))) {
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
