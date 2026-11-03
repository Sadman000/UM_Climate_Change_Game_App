package com.example.climatechangegameapp.assets.dialogue;

import com.example.climatechangegameapp.dialoguehandling.CharacterActions;
import com.example.climatechangegameapp.dialoguehandling.Characters;
import com.example.climatechangegameapp.dialoguehandling.Dialogue;
import com.example.climatechangegameapp.dialoguehandling.DialogueEvent;
import com.example.climatechangegameapp.dialoguehandling.Response;
import com.example.climatechangegameapp.dialoguehandling.ResponseType;

/*public class JohnDialogueEventDemo extends DialogueEvent {

    @Override
    public void initEvent() {

        dialogueQueue.add(new Dialogue(
                Characters.JOHN,
                "Hey bro, how are you doing",
                CharacterActions.NEUTRAL,
                null
        ));

        dialogueQueue.add(new Dialogue(
                Characters.JOHN,
                "Have you seen the weather? It's been pouring outside!",
                CharacterActions.WORRIED,
                new Response[]{
                        new Response(
                                "yeah its quite bad, heavy weather like this leads to floods...",
                                ResponseType.GOOD,
                                new Dialogue[] {
                                        new Dialogue(
                                                Characters.JOHN,
                                                "Very Observant! Heavy rains can mean floods which are dangerous!",
                                                CharacterActions.HAPPY,
                                                null
                                        )
                                }
                        ),
                        new Response(
                                "I guess its quite bad",
                                ResponseType.NEUTRAL,
                                new Dialogue[] {
                                        new Dialogue(
                                                Characters.JOHN,
                                                "Yeah, I'm worried floods could happen if this continues...",
                                                CharacterActions.NEUTRAL,
                                                null
                                        )
                                }
                        ),
                        new Response(
                                "I don't really pay attention to the weather, why should I care?",
                                ResponseType.BAD,
                                new Dialogue[] {
                                        new Dialogue(
                                                Characters.JOHN,
                                                "Bro, you have to pay attention to the weather! It can affect you more than you think!",
                                                CharacterActions.SHOCKED,
                                                null
                                        ),
                                        new Dialogue(
                                                Characters.JOHN,
                                                "Thunderstorms like these can be the cause of trees being uprooted, or worse, floods!",
                                                CharacterActions.WORRIED,
                                                null
                                        )
                                }
                        )

                }
        ));
    }
}*/
