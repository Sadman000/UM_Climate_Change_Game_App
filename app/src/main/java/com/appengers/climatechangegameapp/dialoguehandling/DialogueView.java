package com.appengers.climatechangegameapp.dialoguehandling;

import android.content.Context;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.ViewCompat;
import androidx.core.graphics.Insets;
import android.widget.ScrollView;
import android.view.Gravity;
import android.text.style.ForegroundColorSpan;
import android.text.Spanned;
import android.text.SpannableString;
import android.graphics.Typeface;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.ArrayDeque;
import android.os.Handler;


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
    private TextView continueIndicator;

    // palette
    private static final int PANEL_COLOR = 0xEB10261C;
    private static final int PANEL_BORDER = 0xFF7BC67E;
    private static final int TAG_COLOR = 0xFF2E7D4F;
    private static final int CREAM = 0xFFF7F4E8;
    private static final int DARK_GREEN = 0xFF123524;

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

    private GradientDrawable roundedBox(int fill, int stroke, int radius) {
        GradientDrawable box = new GradientDrawable();
        box.setColor(fill);
        box.setStroke(dp(2), stroke);
        box.setCornerRadius(dp(radius));
        return box;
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

        // the text view sets the size of the panel, and the text box stretches to match it
        textView = new TextView(getContext());
        textView.setId(View.generateViewId());
        textView.setTextColor(CREAM);
        textView.setTextSize(18);
        textView.setLineSpacing(0, 1.2f);
        textView.setMinHeight(dp(104));
        textView.setPadding(dp(24), dp(24), dp(40), dp(20));
        textView.setOnClickListener(v -> onTextBoxClicked());

        textBox = new ImageView(getContext());
        textBox.setId(View.generateViewId());
        textBox.setBackground(roundedBox(PANEL_COLOR, PANEL_BORDER, 20));
        textBox.setOnClickListener(v -> onTextBoxClicked());

        LayoutParams boxParams = new LayoutParams(0, 0);
        boxParams.startToStart = textView.getId();
        boxParams.endToEnd = textView.getId();
        boxParams.topToTop = textView.getId();
        boxParams.bottomToBottom = textView.getId();
        addView(textBox, boxParams);

        LayoutParams textParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT);
        textParams.startToStart = LayoutParams.PARENT_ID;
        textParams.endToEnd = LayoutParams.PARENT_ID;
        textParams.bottomToBottom = LayoutParams.PARENT_ID;
        textParams.setMargins(dp(16), 0, dp(16), dp(12));
        addView(textView, textParams);

        // character image, shrinks on short screens
        characterImage = new ImageView(getContext());
        characterImage.setId(View.generateViewId());
        // ensure the bottom of the image has no padding incase the top has empty space
        characterImage.setScaleType(ImageView.ScaleType.FIT_END);

        LayoutParams characterParams = new LayoutParams(dp(180), 0);
        characterParams.startToStart = textBox.getId();
        characterParams.topToTop = LayoutParams.PARENT_ID;
        characterParams.bottomToTop = textBox.getId();
        characterParams.matchConstraintMaxHeight = dp(260);
        characterParams.verticalBias = 1f;
        addView(characterImage, characterParams);

        // name tag, overlaps the top edge of the panel
        characterNameView = new TextView(getContext());
        characterNameView.setId(View.generateViewId());
        characterNameView.setTextColor(CREAM);
        characterNameView.setTextSize(16);
        characterNameView.setTypeface(Typeface.DEFAULT_BOLD);
        characterNameView.setBackground(roundedBox(TAG_COLOR, PANEL_BORDER, 14));
        characterNameView.setPadding(dp(18), dp(4), dp(18), dp(4));
        characterNameView.setTranslationY(dp(16));

        LayoutParams nameParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        nameParams.startToStart = textBox.getId();
        nameParams.bottomToTop = textBox.getId();
        nameParams.setMarginStart(dp(24));
        addView(characterNameView, nameParams);

        // small arrow shown when a tap will continue
        continueIndicator = new TextView(getContext());
        continueIndicator.setText("\u25BC");
        continueIndicator.setTextColor(PANEL_BORDER);
        continueIndicator.setTextSize(14);
        continueIndicator.setVisibility(View.GONE);

        LayoutParams indicatorParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        indicatorParams.endToEnd = textBox.getId();
        indicatorParams.bottomToBottom = textBox.getId();
        indicatorParams.setMargins(0, 0, dp(18), dp(10));
        indicatorParams.setMarginEnd(dp(18));
        addView(continueIndicator, indicatorParams);

        // responses sit beside the character and scroll if they don't fit
        LinearLayout responseContainer = new LinearLayout(getContext());
        responseContainer.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < responseButtons.length; i++)
        {
            Button button = new Button(getContext());
            button.setBackgroundTintList(null);
            button.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(0x553E8E5A),
                    roundedBox(CREAM, TAG_COLOR, 14),
                    null));
            button.setStateListAnimator(null);
            button.setAllCaps(false);
            button.setTextColor(DARK_GREEN);
            button.setTextSize(16);
            button.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            button.setMinHeight(dp(48));
            button.setPadding(dp(18), dp(8), dp(18), dp(8));
            button.setVisibility(View.GONE);

            responseButtons[i] = button;
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            buttonParams.setMargins(0, dp(8), 0, 0);
            responseContainer.addView(button, buttonParams);
        }

        ScrollView responseScroll = new ScrollView(getContext());
        responseScroll.addView(responseContainer);

        LayoutParams responseParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT);
        responseParams.startToEnd = characterImage.getId();
        responseParams.endToEnd = textBox.getId();
        responseParams.topToTop = LayoutParams.PARENT_ID;
        responseParams.bottomToTop = textBox.getId();
        responseParams.matchConstraintMaxWidth = dp(520);
        responseParams.constrainedHeight = true;
        responseParams.verticalBias = 1f;
        responseParams.setMargins(dp(16), 0, dp(16), dp(12));
        responseParams.setMarginStart(dp(16));
        responseParams.setMarginEnd(dp(16));
        addView(responseScroll, responseParams);

        // keep everything clear of the status bar, navigation bar and camera cutout
        ViewCompat.setOnApplyWindowInsetsListener(this, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());

            LayoutParams text = (LayoutParams) textView.getLayoutParams();
            text.leftMargin = dp(16) + bars.left;
            text.rightMargin = dp(16) + bars.right;
            text.bottomMargin = dp(12) + bars.bottom;
            text.setMarginStart(getLayoutDirection() == LAYOUT_DIRECTION_RTL ? text.rightMargin : text.leftMargin);
            text.setMarginEnd(getLayoutDirection() == LAYOUT_DIRECTION_RTL ? text.leftMargin : text.rightMargin);
            textView.setLayoutParams(text);

            LayoutParams character = (LayoutParams) characterImage.getLayoutParams();
            character.topMargin = bars.top;
            characterImage.setLayoutParams(character);

            LayoutParams responses = (LayoutParams) responseScroll.getLayoutParams();
            responses.topMargin = bars.top + dp(8);
            responseScroll.setLayoutParams(responses);

            return windowInsets;
        });
    }

    private void hideResponseButtons()
    {
        for (Button button : responseButtons) {
            button.setVisibility(View.GONE);
            button.setOnClickListener(null);
        }
        continueIndicator.setVisibility(View.GONE);
    }

    private void displayResponseButtons()
    {
        Response[] responses = currentDialogue.getResponses();

        hideResponseButtons();

        if (responses == null || responses.length == 0) {
            continueIndicator.setVisibility(View.VISIBLE);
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
        // responses appear once typing has finished
        hideResponseButtons();
        startTyping();
        characterImage.setImageBitmap(currentDialogue.getCharacterSprite());
    }

    private void startTyping()
    {
        textCharIndex = 0;
        isPrintingtext = true;
        textView.setText("");

        if (text == null || text.isEmpty()){
            isPrintingtext = false;
            displayResponseButtons();
            return;
        }

        typingTask = new Runnable() {
            @Override
            public void run() {
                if (!isPrintingtext){
                    return;
                }

                textCharIndex = text.offsetByCodePoints(textCharIndex, 1); // handles emojis better
                showTypedText();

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

    // lays out the whole line at once and hides the untyped part, so the box doesn't resize
    private void showTypedText() {
        SpannableString line = new SpannableString(text);
        line.setSpan(new ForegroundColorSpan(Color.TRANSPARENT), textCharIndex, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(line);
    }

    @Override
    protected void onDetachedFromWindow() {
        stopTyping();
        super.onDetachedFromWindow();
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
