package com.seg2505.uTaste.custom;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable; // Import Drawable
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.seg2505.uTaste.R; // Make sure this matches your package

public class LabeledEditText extends LinearLayout {

    private TextView labelTextView;
    private EditText inputEditText;

    private String label = "";
    private boolean editable = true;

    @ColorInt
    private int colorEnabled;
    @ColorInt
    private int colorDisabled;

    private ColorStateList originalHintColors;
    private Drawable originalEditTextBackground; // To store and restore the original background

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
        inputEditText = findViewById(R.id.le_text); // Ensure this ID matches your view_labeled_edittext.xml

        // Store original properties
        originalHintColors = inputEditText.getHintTextColors();
        originalEditTextBackground = inputEditText.getBackground();

        // Initialize with overall default colors first.
        this.colorEnabled = ContextCompat.getColor(context, R.color.default_labeled_edit_text_enabled_color);
        this.colorDisabled = ContextCompat.getColor(context, R.color.default_labeled_edit_text_disabled_color);

        boolean initialEditableState = false; // Default editable state
        String initialLabel = "";        // Default label

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.LabeledEditText, 0, 0);

            initialLabel = a.getString(R.styleable.LabeledEditText_labelText);
            if (initialLabel == null) {
                initialLabel = "";
            }

            initialEditableState = a.getBoolean(R.styleable.LabeledEditText_editable, initialEditableState);

            // Override with XML attributes if they are provided.
            this.colorEnabled = a.getColor(R.styleable.LabeledEditText_enabledColor, this.colorEnabled);
            this.colorDisabled = a.getColor(R.styleable.LabeledEditText_disabledColor, this.colorDisabled);

            a.recycle();
        }

        // Apply the determined initial states using setters
        setLabel(initialLabel);
        setEditable(initialEditableState); // This will trigger updateEditTextState()
    }

    private void updateEditTextState() {
        if (inputEditText == null) return; // Guard against null if called prematurely

        if (editable) {
            inputEditText.setEnabled(true); // Ensure it's enabled for interaction
            inputEditText.setFocusable(true);
            inputEditText.setFocusableInTouchMode(true);
            inputEditText.setClickable(true);
            inputEditText.setLongClickable(true);
            inputEditText.setCursorVisible(true);
            inputEditText.setTextColor(colorEnabled);
            if (originalHintColors != null) {
                inputEditText.setHintTextColor(originalHintColors);
            }
            inputEditText.setBackground(originalEditTextBackground); // Restore original background (line)
        } else {
            // Making it "read-only" without the line and using disabledColor
            inputEditText.setEnabled(true); // Keep it "enabled" for styling consistency (e.g. to remove background)
            inputEditText.setFocusable(false);
            inputEditText.setFocusableInTouchMode(false);
            inputEditText.setClickable(false);
            inputEditText.setLongClickable(false); // Consider true if you want copy/paste
            inputEditText.setCursorVisible(false);
            inputEditText.setTextColor(colorDisabled);
            // If you want the hint to also use the disabled color when not editable:
            // if (originalHintColors != null) { // Or a specific disabled hint color
            //    inputEditText.setHintTextColor(colorDisabled);
            // }
            inputEditText.setBackground(null); // Remove background line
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
        updateEditTextState(); // Update visual state when editable changes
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
            // Text color might need to be reapplied after setText if state is non-editable
            updateEditTextState();
        }
    }

    public EditText getInputEditText() { // Allow access to the underlying EditText if needed
        return inputEditText;
    }

    // Programmatic setters for colors
    public void setEnabledColor(@ColorInt int color) {
        this.colorEnabled = color;
        updateEditTextState(); // Re-apply state with new color
    }

    public void setDisabledColor(@ColorInt int color) {
        this.colorDisabled = color;
        updateEditTextState(); // Re-apply state with new color
    }
}
