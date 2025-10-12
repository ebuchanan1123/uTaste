package com.seg2505.uTaste.custom;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.seg2505.uTaste.R;

/**
 * Custom component combining a label and an EditText.
 * Provides a consistent labeled field UI used throughout the app.
 * */
public class LabeledEditText extends LinearLayout {

    private TextView labelTextView;
    private EditText inputEditText;
    private TextView errorTextView;

    private String label = "";
    private String fieldText = "";
    private boolean editable = true;

    private String errorMsg = null;

    @ColorInt
    private int colorEnabled;
    @ColorInt
    private int colorDisabled;

    private int inputType = -1;


    // Constructors needed by android for custom views

    /**
     * Constructor for LabeledEditText.
     * @param context The context of the application.
     */
    public LabeledEditText(Context context) {
        super(context);
        init(context, null);
    }

    /**
     * Constructor for LabeledEditText with attributes.
     * @param context The context of the application.
     * @param attrs The attribute set.
     */
    public LabeledEditText(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    /**
     * Constructor for LabeledEditText with attributes and style.
     * @param context The context of the application.
     * @param attrs The attribute set.
     * @param defStyleAttr The default style attribute.
     */
    public LabeledEditText(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    /**
     * Initializes the view by inflating the layout and setting up attributes.
     * @param context The context of the application.
     * @param attrs The attribute set.
     */
    private void init(Context context, @Nullable AttributeSet attrs) {
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_labeled_edittext, this, true);

        labelTextView = findViewById(R.id.le_label);
        inputEditText = findViewById(R.id.le_text);

        if (inputEditText != null) {
            inputEditText.setSaveEnabled(false);
        }


        this.colorEnabled = ContextCompat.getColor(context, R.color.default_labeled_edit_text_enabled_color);
        this.colorDisabled = ContextCompat.getColor(context, R.color.default_labeled_edit_text_disabled_color);

        boolean initialEditableState = false;
        String initialLabel = "";

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.LabeledEditText, 0, 0);

            initialLabel = a.getString(R.styleable.LabeledEditText_labelText);
            if (initialLabel == null) {
                initialLabel = "";
            }

            fieldText = a.getString(R.styleable.LabeledEditText_fieldText);
            initialEditableState = a.getBoolean(R.styleable.LabeledEditText_editable, initialEditableState);

            this.colorEnabled = a.getColor(R.styleable.LabeledEditText_enabledColor, this.colorEnabled);
            this.colorDisabled = a.getColor(R.styleable.LabeledEditText_disabledColor, this.colorDisabled);
            this.errorMsg = a.getString(R.styleable.LabeledEditText_errorMsg);

            inputType = a.getInt(R.styleable.LabeledEditText_android_inputType, -1);

            a.recycle();
        }


        setLabel(initialLabel);

        // find error text view (exists in layout)
        errorTextView = findViewById(R.id.le_error_msg);

        // apply initial error message if provided
        setErrorMsg(errorMsg);

        if (fieldText != null) setText(fieldText);
        setEditable(initialEditableState);

        if (inputType != -1 && inputEditText != null) {
            inputEditText.setInputType(inputType);
        }
    }

    /*
    * Changes the look and behavior of the edit text based on the editable field.
    * */
    private void updateEditTextState() {
        if (inputEditText == null) return;

        if (editable) {
            findViewById(R.id.edit_icon).setVisibility(VISIBLE);
            inputEditText.setEnabled(true);
            inputEditText.setFocusable(true);
            inputEditText.setFocusableInTouchMode(true);
            inputEditText.setClickable(true);
            inputEditText.setLongClickable(true);
            inputEditText.setCursorVisible(true);
            inputEditText.setTextColor(resolveTextColor());

        } else {
            findViewById(R.id.edit_icon).setVisibility(GONE);

            inputEditText.setEnabled(true);
            inputEditText.setFocusable(false);
            inputEditText.setFocusableInTouchMode(false);
            inputEditText.setClickable(false);
            inputEditText.setLongClickable(false);
            inputEditText.setCursorVisible(false);
            inputEditText.setTextColor(resolveTextColor());

        }

        if (inputType!=-1){ // TODO may need some cleaning up
            findViewById(R.id.edit_icon).setVisibility(GONE);
        }
    }

    private boolean hasError() {
        return errorMsg != null && !errorMsg.isEmpty();
    }

    @ColorInt
    private int resolveTextColor() {
        if (hasError()) {
            return ContextCompat.getColor(getContext(), R.color.error_color);
        }
        return editable ? colorEnabled : colorDisabled;
    }

    /**
     * Set an error message. If null or empty, the error is cleared. When an error exists,
     * the edit text text color becomes the error color and the message is shown. When cleared,
     * the edit text color reverts to enabled/disabled color and the message view is made INVISIBLE
     * (not GONE) so layout size stays constant.
     */
    public void setErrorMsg(String msg) {
        this.errorMsg = msg;
        if (errorTextView != null) {
            if (msg == null || msg.isEmpty()) {
                errorTextView.setText("");
                errorTextView.setVisibility(INVISIBLE);
            } else {
                errorTextView.setText(msg);
                errorTextView.setVisibility(VISIBLE);
            }
        }
        updateEditTextState();
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    /**
     * Sets the label text.
     * @param label The label text to set.
     */
    public void setLabel(String label) {
        this.label = label;
        if (labelTextView != null) {
            labelTextView.setText(label);
        }
    }

    /**
     * Gets the label text.
     * @return The label text.
     */
    public String getLabel() {
        return label;
    }

    /**
     * Sets whether the EditText is editable.
     * @param editable True if the EditText should be editable, false otherwise.
     */
    public void setEditable(boolean editable) {
        this.editable = editable;
        updateEditTextState();
    }

    /**
     * Returns whether the EditText is editable.
     * @return True if the EditText is editable, false otherwise.
     */
    public boolean isEditable() {
        return editable;
    }

    /**
     * Gets the text from the EditText.
     * @return The text from the EditText.
     */
    public String getText() {
        if (inputEditText != null) {
            return inputEditText.getText().toString();
        }
        return "";
    }

    /**
     * Sets the text of the EditText.
     * @param text The text to set.
     */
    public void setText(String text) {
        if (inputEditText != null) {
            inputEditText.setText(text);

            updateEditTextState();
        }
    }

    /**
     * Gets the EditText view.
     * @return The EditText view.
     */
    public EditText getInputEditText() {
        return inputEditText;
    }

    /**
     * Sets the color of the EditText when enabled.
     * @param color The color to set.
     */
    public void setEnabledColor(@ColorInt int color) {
        this.colorEnabled = color;
        updateEditTextState();
    }
    /**
     * Sets the color of the EditText when disabled.
     * @param color The color to set.
     */
    public void setDisabledColor(@ColorInt int color) {
        this.colorDisabled = color;
        updateEditTextState();
    }
    /**
     * Gets the EditText view.
     * @return The EditText view.
     */
    public EditText getEditText() {
        return findViewById(R.id.le_text);
    }
    /**
     * Sets the text of the EditText field.
     * @param text The text to set.
     */
    public void setFieldText(String text) {
        if (text == null) text = "";
        if (!text.equals(getEditText().getText().toString())) {
            getEditText().setText(text);
        }
    }
    /**
     * Gets the text of the EditText field.
     * @return The text of the EditText field.
     */
    public String getFieldText() {
        return getEditText().getText().toString();
    }
}
