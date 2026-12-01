package com.appengers.climatechangegameapp.dialoguehandling;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.ArrayDeque;
import android.os.Handler;

import com.google.android.material.button.MaterialButton;

/**
 * DialogueView will handle drawing the Dialogue via a dialogue box as well as the character and backdrop
 * and will handle the buttons for responses. DialogueView acts as an Android View instead of printing to
 * the canvas
 *
 * @author Sadra
 */
// should extend some layout
// Disable Interact button and Joystick while DialogueView is running.
public class DialogueView extends ConstraintLayout {

    private boolean isDialogueRunning = false;
    private Dialogue currentDialogue;
    private DialogueEvent dialogueEvent;
    private ArrayDeque<Dialogue> dialogueQueue;
    private ImageView characterImage;
    private ImageView textBox;
    private String characterName;

    private ImageView backdrop;

    private TextView textView;
    private TextView characterNameView;
    private String text;

    private Button[] responseButtons = new Button[3];

    private boolean isPrintingtext;

    private final Handler typingHandler = new Handler(Looper.getMainLooper());

    private Runnable typingTask;
    private int textCharIndex = 0;
    private int TEXT_DELAY = 35;


    public interface OnDialogueStateChangedListener {
        void onDialogueStateChanged(boolean running);
    }

    private OnDialogueStateChangedListener stateListener;

    public DialogueView(Context context){
        super(context);
        init();
    }

    public DialogueView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    public void startEvent(DialogueEvent event){
        if (dialogueEvent != null) {
            return;
        }
        isDialogueRunning = true;
        dialogueEvent = event;
        dialogueQueue = event.getDialogueQueue();
        backdrop.setImageBitmap(event.getBackdrop());


        setVisibility(View.VISIBLE);

        if (stateListener != null) {
            stateListener.onDialogueStateChanged(true);
        }

        nextDialogue();
    }

    public void update(float deltaTime)
    {
        if (text == null || textView == null || text == ""){
            return;
        }
        textView.setText(text.substring(0, textCharIndex));
        if(textCharIndex < text.length()){
            textCharIndex++;
        }
    }

    private Dialogue nextDialogue()
    {
        // stop rendering new Text
        stopTyping();

        Dialogue next = dialogueQueue.poll();
        if (next == null){
            endEvent();
            return next; // check if there is any reason for this line to exits or can we remove it
        }
        currentDialogue = next;
        characterName = currentDialogue.getCharacterName();
        text = currentDialogue.getText();
        characterImage.setImageBitmap(currentDialogue.getCharacterSprite());
        displayDialogue();
        return next;
    }

    private int dp(int value) {
        return Math.round(value *
                getResources().getDisplayMetrics().density);
    }

    // init will always run first before any other method
    public void init()
    {
        setClickable(true);

        // backdrop
        backdrop = new ImageView(getContext());
        backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);

        LayoutParams backdropParams = new LayoutParams(0, 0);
        backdropParams.topToTop = LayoutParams.PARENT_ID;
        backdropParams.startToStart = LayoutParams.PARENT_ID;
        backdropParams.endToEnd = LayoutParams.PARENT_ID;
        backdropParams.bottomToBottom = LayoutParams.PARENT_ID;

        addView(backdrop, backdropParams);

        // text box

        GradientDrawable borderDrawable = new GradientDrawable();
        borderDrawable.setShape(GradientDrawable.RECTANGLE);
        borderDrawable.setColor(Color.BLACK); // Background fill inside border
        borderDrawable.setStroke(dp(5), Color.argb(255, 0, 100, 0)); // Border thickness & color
        borderDrawable.setCornerRadius(16f); // Optional: rounded corners in px

        textBox = new ImageView(getContext());
        textBox.setId(DialogueView.generateViewId());
        textBox.setScaleType(ImageView.ScaleType.FIT_XY);
        //textBox.setBackgroundColor(Color.BLACK);
        textBox.setBackground(borderDrawable);
        //textBox.setImageBitmap(); no sprite yet
        textBox.setOnClickListener(v -> onTextBoxClicked());

        LayoutParams boxParams = new LayoutParams(0, dp(120));
        boxParams.startToStart = LayoutParams.PARENT_ID;
        boxParams.endToEnd = LayoutParams.PARENT_ID;
        boxParams.bottomToBottom = LayoutParams.PARENT_ID;
        boxParams.setMargins(dp(12), 0, dp(12), 0);

        addView(textBox, boxParams);

        // character image
        characterImage = new ImageView(getContext());
        // ensure the bottom of the image has no padding incase the top has empty space
        characterImage.setScaleType(ImageView.ScaleType.FIT_END);

        LayoutParams characterParams = new LayoutParams(dp(180), dp(260));

        characterParams.startToStart = textBox.getId();
        characterParams.bottomToTop = textBox.getId();
        //characterParams.leftMargin = dp(16);

        addView(characterImage, characterParams);

        characterNameView = new TextView(getContext());
        characterNameView.setTextColor(Color.WHITE);
        characterNameView.setTextSize(18);
        borderDrawable.setCornerRadius(0);
        characterNameView.setBackground(borderDrawable);
        characterNameView.setId(View.generateViewId());

        //characterNameView.setBackgroundColor(Color.BLACK);

        LayoutParams nameParams = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(26));
        nameParams.startToStart = textBox.getId();
        //nameParams.endToEnd = textBox.getId();
        nameParams.bottomToTop = textBox.getId();
        characterNameView.setPadding(dp(10), 0, dp(10), 0);
        nameParams.setMargins(dp(24), 0, dp(24), 0);

        addView(characterNameView, nameParams);

        textView = new TextView(getContext());
        textView.setTextColor(Color.WHITE);
        textView.setTextSize(18);
        textView.setOnClickListener(v -> onTextBoxClicked());

        LayoutParams textParams = new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
        textParams.startToStart = textBox.getId();
        textParams.endToEnd = textBox.getId();
        textParams.topToTop= textBox.getId();
        textParams.setMargins(dp(24), dp(20), dp(24), 0);

        addView(textView, textParams);

        LinearLayout responseContainer = new LinearLayout(getContext());
        responseContainer.setOrientation(LinearLayout.VERTICAL);
        LayoutParams responseContainerParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT);
        responseContainerParams.startToStart = LayoutParams.PARENT_ID;
        responseContainerParams.endToEnd = textBox.getId();
        responseContainerParams.bottomToTop = textBox.getId();
        responseContainerParams.setMargins(dp(16), 0, dp(16), dp(32));

        for (int i = 0; i < responseButtons.length; i++)
        {
            Button button = new Button(getContext());
            button.setBackgroundTintList(ColorStateList.valueOf(Color.argb(255, 248, 200, 220)));

            responseButtons[i] = button;
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            buttonParams.setMargins(dp(180), 0, dp(50), 0);
            responseContainer.addView(button, buttonParams);
        }

        // Add the container to DialogueView
        addView(responseContainer, responseContainerParams);
    }

    private void displayResponseButtons()
    {
        Response[] responses = currentDialogue.getResponses();

        for (Button button : responseButtons) {
            button.setVisibility(View.GONE);
            button.setOnClickListener(null);
        }

        if (responses == null || responses.length == 0) {
            return;
        }

        int count = Math.min(responses.length, responseButtons.length);

        for (int i = 0; i < count; i++) {
            Button button = responseButtons[i];
            Response response = responses[i];

            button.setText(responses[i].getText());
            button.setVisibility(View.VISIBLE);

            // Response branching can be implemented here later
            button.setOnClickListener(v -> onResponseButtonClicked(response));
        }
    }
    private void displayDialogue()
    {
        characterNameView.setText(characterName);
        startTyping();
        characterImage.setImageBitmap(currentDialogue.getCharacterSprite());

        displayResponseButtons();
    }

    private void startTyping()
    {
        textCharIndex = 0;
        isPrintingtext = true;
        textView.setText("");

        if (text == null || text.isEmpty()){
            // finish typing
            return;
        }

        typingTask = new Runnable() {
            @Override
            public void run() {
                if (!isPrintingtext){
                    return;
                }

                textCharIndex = text.offsetByCodePoints(textCharIndex, 1); // handles emojis better
                textView.setText(text.substring(0, textCharIndex));

                if (textCharIndex < text.length()){
                    typingHandler.postDelayed(this, TEXT_DELAY);
                } else {
                    isPrintingtext = false;
                    displayResponseButtons();
                }
            }
        };
        typingHandler.postDelayed(typingTask, TEXT_DELAY);
    }

    private void stopTyping() {
        if (typingTask != null) {
            typingHandler.removeCallbacks(typingTask);
            typingTask = null;
        }

        isPrintingtext = false;
    }

    private void finishTyping() {
        stopTyping();

        textView.setText(text == null ? "" : text);

        displayResponseButtons();
    }

    private void onResponseButtonClicked(Response response)
    {
        Dialogue[] responseDialogue = response.getReply();
        if (responseDialogue != null) {
            for (int i = responseDialogue.length-1; i >= 0; i--) {
                if (responseDialogue[i] != null){
                    dialogueQueue.addFirst(responseDialogue[i]);
                }
            }
        }
        nextDialogue();
    }

    private void onTextBoxClicked()
    {
        if (currentDialogue == null){
            return;
        }

        if (isPrintingtext){
            finishTyping();
            return;
        }

        Response[] responses = currentDialogue.getResponses();
        if (responses == null){
            nextDialogue(); // nextDialogue will handle ending it for us
        }
        // only skip to the next dialogue if there are no responses to chose from
        if (responses != null && responses.length == 0)
        {
            nextDialogue();
        }
    }

    public void setOnDialogueStateChangedListener(
            OnDialogueStateChangedListener listener) {
        stateListener = listener;
    }

    public void endEvent() {
        dialogueEvent = null;
        currentDialogue = null;

        characterName = null;
        text = null;

        isDialogueRunning = false;
        isPrintingtext = false;

        setVisibility(View.GONE);

        if (stateListener != null) {
            stateListener.onDialogueStateChanged(false);
        }

        DialogueManager.finish();
    }

    public boolean isDialogueRunning() {
        return isDialogueRunning;
    }

    public void setIsDialogueRunning(boolean isDialogueRunning) {
        this.isDialogueRunning = isDialogueRunning;
    }
}
