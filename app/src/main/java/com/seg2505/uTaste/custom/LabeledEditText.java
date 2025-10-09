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

/*
* Custom component for reusability of this layout and behavior for consistent look and feel throughout the app
* */
public class LabeledEditText extends LinearLayout {

    private TextView labelTextView;
    private EditText inputEditText;

    private String label = "";
    private String fieldText = "";
    private boolean editable = true;

    @ColorInt
    private int colorEnabled;
    @ColorInt
    private int colorDisabled;

    public LabeledEditText(Context context) {
        super(context);
        init(context, null);
    }

    public LabeledEditText(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public LabeledEditText(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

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
        int inputType = -1;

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

            inputType = a.getInt(R.styleable.LabeledEditText_android_inputType, -1);

            a.recycle();
        }


        setLabel(initialLabel);

        if (fieldText != null) setText(fieldText);
        setEditable(initialEditableState);

        if (inputType != -1 && inputEditText != null) {
            inputEditText.setInputType(inputType);
        }
    }

    /*
    * This is to change the look and behavior of the edit text based on the editable field.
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
            inputEditText.setTextColor(colorEnabled);

        } else {
            findViewById(R.id.edit_icon).setVisibility(GONE);

            inputEditText.setEnabled(true);
            inputEditText.setFocusable(false);
            inputEditText.setFocusableInTouchMode(false);
            inputEditText.setClickable(false);
            inputEditText.setLongClickable(false);
            inputEditText.setCursorVisible(false);
            inputEditText.setTextColor(colorDisabled);

        }
    }

    public void setLabel(String label) {
        this.label = label;
        if (labelTextView != null) {
            labelTextView.setText(label);
        }
    }

    public String getLabel() {
        return label;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
        updateEditTextState();
    }

    public boolean isEditable() {
        return editable;
    }

    public String getText() {
        if (inputEditText != null) {
            return inputEditText.getText().toString();
        }
        return "";
    }

    public void setText(String text) {
        if (inputEditText != null) {
            inputEditText.setText(text);

            updateEditTextState();
        }
    }

    public EditText getInputEditText() {
        return inputEditText;
    }


    public void setEnabledColor(@ColorInt int color) {
        this.colorEnabled = color;
        updateEditTextState();
    }

    public void setDisabledColor(@ColorInt int color) {
        this.colorDisabled = color;
        updateEditTextState();
    }

    public EditText getEditText() {
        return findViewById(R.id.le_text);
    }

    public void setFieldText(String text) {
        if (text == null) text = "";
        if (!text.equals(getEditText().getText().toString())) {
            getEditText().setText(text);
        }
    }

    public String getFieldText() {
        return getEditText().getText().toString();
    }
}
