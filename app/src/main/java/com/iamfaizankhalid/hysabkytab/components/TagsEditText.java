package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ImageSpan;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.dialogs.TagDialog;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class TagsEditText extends AutoCompleteTextView {
    private static final int[] TAGS_ATTRS = {R.attr.allowSpaceInTag, R.attr.tagsBackground, R.attr.tagsCloseImageLeft, R.attr.tagsCloseImagePadding, R.attr.tagsCloseImageRight, R.attr.tagsPaddingBottom, R.attr.tagsPaddingLeft, R.attr.tagsPaddingRight, R.attr.tagsPaddingTop, R.attr.tagsTextColor, R.attr.tagsTextSize};
    private Integer[] tagsValueArray;
    private boolean removed;
    private final TextWatcher textWatcher;


    private String separator;
    private String lastString;
    private boolean tagsFlag;
    private int tagsTextColor;
    private float defaultTagsTextSize;
    private int tagsBackground;
    private Drawable tagsDrawable;
    private int closeDrawableLeft;
    private Drawable tagsEditTextDrawable;
    private int closeDrawableRight;
    private int defaultTagsCloseImagePadding;
    private int defaultTagsPadding;
    private int tagsValue;
    private int tagsEditTextValue;
    private int defaultTagsBottomPadding;
    private boolean tagsWithSpacesEnabled;
    private boolean tagsEditTextFlag;
    private List<TagImageSpan> tagsTagImageSpanList;
    private List<Tag> tagList;
    private Callback tagsListener;
    private Context tagsContext;

    private static final class Tag implements Parcelable {
        public static final Parcelable.Creator<Tag> CREATOR = new TagCreator();


        private int tagIndex;
        private int tagSize;
        private String tagText;
        private boolean tagFlag;
        private int tagColor;

        static class TagCreator implements Parcelable.Creator {
            TagCreator() {
            }

            @Override

            public Tag createFromParcel(Parcel parcel) {
                return new Tag(parcel);
            }

            @Override

            public Tag[] newArray(int tagCreatorValue) {
                return new Tag[tagCreatorValue];
            }
        }

        public int getTagSize() {
            return this.tagSize;
        }


        public int getTagIndex() {
            return this.tagIndex;
        }


        public void setTagSize(int size) {
            this.tagSize = size;
        }


        public void setTagIndex(int length) {
            this.tagIndex = length;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        public int getTagColor() {
            return this.tagColor;
        }

        public String getTagText() {
            return this.tagText;
        }

        public boolean isTagFlag() {
            return this.tagFlag;
        }

        public void setTagColor(int color) {
            this.tagColor = color;
        }

        public void setTagText(String tagsText) {
            this.tagText = tagsText;
        }

        public void setTagFlag(boolean flag) {
            this.tagFlag = flag;
        }

        @Override
        public void writeToParcel(Parcel parcel, int writeValue) {
            parcel.writeInt(this.tagIndex);
            parcel.writeInt(this.tagSize);
            parcel.writeString(this.tagText);
            parcel.writeInt(this.tagColor);
            parcel.writeInt(this.tagFlag ? 1 : 0);
        }

        private Tag() {
        }

        protected Tag(Parcel parcel) {
            this.tagIndex = parcel.readInt();
            this.tagSize = parcel.readInt();
            this.tagText = parcel.readString();
            this.tagColor = parcel.readInt();
            this.tagFlag = parcel.readInt() == 1;
        }
    }

    class TagsTextWatcher implements TextWatcher {
        TagsTextWatcher() {
        }

        @Override
        public void afterTextChanged(Editable editable) {
            if (TagsEditText.this.tagsFlag) {
                TagsEditText.this.onTagsTextChanged();
            }
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
        }
    }

    class OnGlobalLayoutListenerHandler implements ViewTreeObserver.OnGlobalLayoutListener {
        OnGlobalLayoutListenerHandler() {
        }

        @Override
        public void onGlobalLayout() {
            if (Build.VERSION.SDK_INT >= 16) {
                TagsEditText.this.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            } else {
                TagsEditText.this.getViewTreeObserver().removeGlobalOnLayoutListener(this);
            }
            TagsEditText tagsEditText = TagsEditText.this;
            tagsEditText.addTextChangedListener(tagsEditText.textWatcher);
            TagsEditText.this.textWatcher.afterTextChanged(TagsEditText.this.getText());
        }
    }

    class TagClickableSpan extends ClickableSpan {


        final TagImageSpan tagTagImageSpan;

        TagClickableSpan(TagImageSpan tagImageSpan) {
            this.tagTagImageSpan = tagImageSpan;
        }

        @Override
        public void onClick(View clickedView) {
            Editable clickEditable = ((EditText) clickedView).getText();
            TagsEditText.this.tagsFlag = false;
            TagsEditText.this.removeTagSpan(clickEditable, this.tagTagImageSpan, true);
            TagsEditText.this.tagsFlag = true;
            if (TagsEditText.this.tagsListener != null) {
                TagsEditText.this.tagsListener.onTagClicked(this.tagTagImageSpan.getSource());
            }
        }
    }

    private static final class TagImageSpan extends ImageSpan {


        private Tag tagImageSpanTag;

        public TagImageSpan(Drawable drawable, String tagImageSpanText) {
            super(drawable, tagImageSpanText);
        }


        public void setTagImageSpanTag(Tag tag) {
            this.tagImageSpanTag = tag;
        }

        public Tag getTagImageSpanTag() {
            return this.tagImageSpanTag;
        }
    }

    public interface Callback {
        void onTagsChanged(Collection<String> collection);

        void onTagAdded();

        void onTagClicked(String source);
    }

    public TagsEditText(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.separator = " ";
        this.lastString = "";
        this.tagsFlag = true;
        this.tagsBackground = 0;
        this.closeDrawableLeft = 0;
        this.closeDrawableRight = 0;
        this.tagsWithSpacesEnabled = false;
        this.tagsEditTextFlag = false;
        this.tagsTagImageSpanList = new ArrayList<>();
        this.tagList = new ArrayList<>();
        this.tagsValueArray = new Integer[]{Integer.valueOf(R.color.blue), Integer.valueOf(R.color.color_monday), Integer.valueOf(R.color.color_thursday), Integer.valueOf(R.color.color_tuesday), Integer.valueOf(R.color.color_saturday), Integer.valueOf(R.color.color_sunday), Integer.valueOf(R.color.color_Sep), Integer.valueOf(R.color.color_friday), Integer.valueOf(R.color.color_wednesday), Integer.valueOf(R.color.color_Jan), Integer.valueOf(R.color.color_feb), Integer.valueOf(R.color.color_Mar), Integer.valueOf(R.color.color_May), Integer.valueOf(R.color.color_Apr), Integer.valueOf(R.color.color_Jul), Integer.valueOf(R.color.color_June), Integer.valueOf(R.color.color_Oct), Integer.valueOf(R.color.color_Dec), Integer.valueOf(R.color.color_Nov)};
        this.removed = true;
        this.textWatcher = new TagsTextWatcher();
        initializeAttributes(attributeSet, 0, 0);
        this.tagsContext = context;
    }

    private void appendTagSpan(SpannableStringBuilder spannableStringBuilder, TagImageSpan tagImageSpan) {
        String source = tagImageSpan.getSource();
        spannableStringBuilder.append((CharSequence) source).append((CharSequence) this.separator);
        int length = spannableStringBuilder.length();
        int spannableValue = length - (source.length() + 1);
        int appendValue = length - 1;
        spannableStringBuilder.setSpan(tagImageSpan, spannableValue, appendValue, 33);
        spannableStringBuilder.setSpan(new TagClickableSpan(tagImageSpan), spannableValue, appendValue, 33);
    }

    private void populateTagsFromList(List<Tag> list) {
        this.tagsFlag = false;
        getText().clear();
        Iterator<Tag> tagIterator = list.iterator();
        while (tagIterator.hasNext()) {
            getText().append((CharSequence) tagIterator.next().getTagText()).append((CharSequence) this.separator);
        }
        String string = getText().toString();
        this.lastString = string;
        if (!TextUtils.isEmpty(string)) {
            getText().append("\n");
        }
        this.tagsFlag = true;
    }

    private void applyTagsFromText(String tagsEditText) {
        if (tagsEditText.length() != 0) {
            addTagFromText(tagsEditText);
            SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
            Iterator<TagImageSpan> tagsEditTextIterator = this.tagsTagImageSpanList.iterator();
            while (tagsEditTextIterator.hasNext()) {
                appendTagSpan(spannableStringBuilder, tagsEditTextIterator.next());
            }
            int size = this.tagList.size();
            for (int index = this.tagsTagImageSpanList.size(); index < size; index++) {
                Tag tag = this.tagList.get(index);
                String tagText = tag.getTagText();
                if (tag.isTagFlag()) {
                    TextView textViewM = createTextViewFromText(tagText, R.color.hk_green);
                    if (textViewM != null) {
                        Drawable drawableL = createDrawableFromView(textViewM);
                        drawableL.setBounds(0, 0, drawableL.getIntrinsicWidth(), drawableL.getIntrinsicHeight());
                        TagImageSpan tagImageSpan = new TagImageSpan(drawableL, tagText);
                        appendTagSpan(spannableStringBuilder, tagImageSpan);
                        tagImageSpan.setTagImageSpanTag(tag);
                        this.tagsTagImageSpanList.add(tagImageSpan);
                    }
                } else {
                    spannableStringBuilder.append((CharSequence) tagText);
                }
            }
            getText().clear();
            getText().append((CharSequence) spannableStringBuilder);
            setMovementMethod(LinkMovementMethod.getInstance());
            setSelection(spannableStringBuilder.length());
            if (this.tagsListener == null || tagsEditText.equals(this.lastString)) {
                return;
            }
            this.tagsListener.onTagsChanged(getListList(this.tagsTagImageSpanList));
        }
    }

    private static CharSequence[] createTextsFromList(List<TagImageSpan> list) {
        int size = list.size();
        CharSequence[] charSequenceArr = new CharSequence[size];
        for (int index = 0; index < size; index++) {
            charSequenceArr[index] = list.get(index).getSource();
        }
        return charSequenceArr;
    }

    private static List<String> getListList(List<TagImageSpan> list) {
        ArrayList<String> arrayList = new ArrayList<>(list.size());
        for (TagImageSpan tagImageSpan : list) {
            arrayList.add(tagImageSpan.getSource());
        }
        return arrayList;
    }

    private Drawable createDrawableFromView(View textViewM) {
        Bitmap bitmapCopy;
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, 0);
        textViewM.measure(iMakeMeasureSpec, iMakeMeasureSpec);
        textViewM.layout(0, 0, textViewM.getMeasuredWidth(), textViewM.getMeasuredHeight());
        Canvas canvas = new Canvas(Bitmap.createBitmap(textViewM.getMeasuredWidth(), textViewM.getMeasuredHeight(), Bitmap.Config.ARGB_8888));
        canvas.translate(-textViewM.getScrollX(), -textViewM.getScrollY());
        textViewM.draw(canvas);
        textViewM.setDrawingCacheEnabled(true);
        Bitmap drawingCache = textViewM.getDrawingCache();
        if (drawingCache != null) {
            bitmapCopy = drawingCache.copy(Bitmap.Config.ARGB_8888, true);
        } else {
            Toast.makeText(this.tagsContext, "Max number tags reached", 0).show();
            TagDialog.dialog.dismiss();
            bitmapCopy = null;
        }
        textViewM.destroyDrawingCache();
        return new BitmapDrawable(getResources(), bitmapCopy);
    }

    private TextView createTextViewFromText(String tagsEditText, int hkGreen) {
        TextView textView = new TextView(getContext());
        if (getWidth() > 0) {
            textView.setMaxWidth(getWidth() - 50);
        }
        textView.setText(tagsEditText);
        textView.setTextSize(0, this.defaultTagsTextSize);
        textView.setTextColor(this.tagsTextColor);
        textView.setPadding(this.defaultTagsPadding, this.tagsEditTextValue, this.tagsValue, this.defaultTagsBottomPadding);
        if (Build.VERSION.SDK_INT >= 16) {
            textView.setBackground(getResources().getDrawable(R.drawable.round_corners));
            ViewUtils.tintTextViewBackground(textView, ContextCompat.getColor(getContext(), R.color.colorPrimaryDark));
        } else {
            textView.setBackgroundColor(getResources().getColor(this.tagsValueArray[0].intValue()));
        }
        textView.setCompoundDrawablesWithIntrinsicBounds(this.tagsDrawable, (Drawable) null, this.tagsEditTextDrawable, (Drawable) null);
        textView.setCompoundDrawablePadding(this.defaultTagsCloseImagePadding);
        return textView;
    }

    private int calculateContext(Context context, int defaultTagsTextColor) {
        return Build.VERSION.SDK_INT >= 23 ? ContextCompat.getColor(context, defaultTagsTextColor) : context.getResources().getColor(defaultTagsTextColor);
    }

    private String formatText(String tagsEditText) {
        StringBuilder builder = new StringBuilder();
        for (Tag tag : this.tagList) {
            if (tag.isTagFlag()) {
                builder.append(tag.getTagText());
                builder.append(this.separator);
            }
        }
        return tagsEditText.replace(builder.toString(), "");
    }

    private void initializeAttributes(AttributeSet attributeSet, int attributeValue, int initializeValue) {
        Context context = getContext();
        if (attributeSet == null) {
            this.tagsWithSpacesEnabled = false;
            this.tagsTextColor = calculateContext(context, R.color.defaultTagsTextColor);
            this.defaultTagsTextSize = context.getResources().getDimensionPixelSize(R.dimen.defaultTagsTextSize);
            this.tagsEditTextDrawable = ContextCompat.getDrawable(context, R.drawable.tag_close);
            this.defaultTagsCloseImagePadding = context.getResources().getDimensionPixelSize(R.dimen.defaultTagsCloseImagePadding);
            this.tagsValue = context.getResources().getDimensionPixelSize(R.dimen.defaultTagsPadding);
            this.defaultTagsPadding = context.getResources().getDimensionPixelSize(R.dimen.defaultTagsPadding);
            this.tagsEditTextValue = context.getResources().getDimensionPixelSize(R.dimen.defaultTagsPadding);
            this.defaultTagsBottomPadding = context.getResources().getDimensionPixelSize(R.dimen.defaultTagsPadding);
        } else {
            TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, TAGS_ATTRS, attributeValue, initializeValue);
            try {
                this.tagsWithSpacesEnabled = typedArrayObtainStyledAttributes.getBoolean(0, false);
                this.tagsTextColor = typedArrayObtainStyledAttributes.getColor(9, calculateContext(context, R.color.defaultTagsTextColor));
                this.defaultTagsTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(10, context.getResources().getDimensionPixelSize(R.dimen.defaultTagsTextSize));
                this.tagsEditTextDrawable = typedArrayObtainStyledAttributes.getDrawable(4);
                this.tagsDrawable = typedArrayObtainStyledAttributes.getDrawable(2);
                this.defaultTagsCloseImagePadding = typedArrayObtainStyledAttributes.getDimensionPixelOffset(3, context.getResources().getDimensionPixelSize(R.dimen.defaultTagsCloseImagePadding));
                this.tagsValue = typedArrayObtainStyledAttributes.getDimensionPixelSize(7, context.getResources().getDimensionPixelSize(R.dimen.defaultTagsPadding));
                this.defaultTagsPadding = typedArrayObtainStyledAttributes.getDimensionPixelSize(6, context.getResources().getDimensionPixelSize(R.dimen.defaultTagsPadding));
                this.tagsEditTextValue = typedArrayObtainStyledAttributes.getDimensionPixelSize(8, context.getResources().getDimensionPixelSize(R.dimen.defaultTagsPadding));
                this.defaultTagsBottomPadding = typedArrayObtainStyledAttributes.getDimensionPixelSize(5, context.getResources().getDimensionPixelSize(R.dimen.defaultTagsPadding));
                typedArrayObtainStyledAttributes.recycle();
            } catch (Throwable exception) {
                typedArrayObtainStyledAttributes.recycle();
                throw exception;
            }
        }
        setMovementMethod(LinkMovementMethod.getInstance());
        setInputType(655361);
        ViewTreeObserver viewTreeObserver = getViewTreeObserver();
        if (viewTreeObserver.isAlive()) {
            viewTreeObserver.addOnGlobalLayoutListener(new OnGlobalLayoutListenerHandler());
        }
    }


    public void removeTagSpan(Editable editable, TagImageSpan tagTagImageSpan, boolean editableFlag) {
        if (this.removed) {
            Tag tagB = tagTagImageSpan.getTagImageSpanTag();
            int editableValue = tagB.getTagIndex();
            int removeValue = tagB.getTagSize();
            int length = tagTagImageSpan.getSource().length() + (editableFlag ? 1 : 0);
            editable.replace(editableValue, editableValue + length, "");
            int size = this.tagList.size();
            for (int index = removeValue + 1; index < size; index++) {
                Tag tag = this.tagList.get(index);
                tag.setTagSize(index - 1);
                tag.setTagIndex(tag.getTagIndex() - length);
            }
            this.tagList.remove(removeValue);
            this.tagsTagImageSpanList.remove(removeValue);
            Callback editableCallback = this.tagsListener;
            if (editableCallback != null) {
                editableCallback.onTagsChanged(getListList(this.tagsTagImageSpanList));
            }
        }
    }


    public void onTagsTextChanged() {
        Callback tagsEditTextCallback;
        this.tagsFlag = false;
        Editable tagsEditTextEditable = getText();
        String string = tagsEditTextEditable.toString();
        boolean zEndsWith = string.endsWith("\n");
        boolean textShrunk = this.lastString.length() > string.length();
        if (this.lastString.endsWith(this.separator) && !string.endsWith("\n") && textShrunk && !this.tagsTagImageSpanList.isEmpty()) {
            List<TagImageSpan> list = this.tagsTagImageSpanList;
            TagImageSpan tagImageSpan = list.get(list.size() - 1);
            Tag tagB = tagImageSpan.getTagImageSpanTag();
            if (tagB.getTagIndex() + tagB.getTagText().length() == string.length()) {
                removeTagSpan(tagsEditTextEditable, tagImageSpan, false);
                string = tagsEditTextEditable.toString();
            }
        }
        if (getFilter() != null) {
            performFiltering(formatText(string), 0);
        }
        if (string.endsWith("\n") || (!this.tagsWithSpacesEnabled && string.endsWith(this.separator) && !textShrunk)) {
            applyTagsFromText(string);
        }
        this.lastString = getText().toString();
        this.tagsFlag = true;
        if (!zEndsWith || (tagsEditTextCallback = this.tagsListener) == null) {
            return;
        }
        tagsEditTextCallback.onTagAdded();
    }

    private void addTagFromText(String tagsEditText) {
        String addText = formatText(tagsEditText);
        if (TextUtils.isEmpty(addText) || addText.equals("\n")) {
            return;
        }
        boolean addFlag = addText.endsWith("\n") || (!this.tagsWithSpacesEnabled && addText.endsWith(this.separator));
        if (addFlag) {
            addText = addText.substring(0, addText.length() - 1).trim();
        }
        Tag tag = new Tag();
        tag.setTagText(addText);
        tag.setTagFlag(addFlag);
        int size = this.tagList.size();
        if (size <= 0) {
            tag.setTagSize(0);
            tag.setTagIndex(0);
        } else {
            Tag tagsEditTextTag = this.tagList.get(size - 1);
            tag.setTagSize(size);
            tag.setTagIndex(tagsEditTextTag.getTagIndex() + tagsEditTextTag.getTagText().length() + 1);
        }
        this.tagList.add(tag);
    }

    public List<String> getTags() {
        return getListList(this.tagsTagImageSpanList);
    }

    @Override
    public void onRestoreInstanceState(Parcelable parcelable) {
        if (!(parcelable instanceof Bundle)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        Context context = getContext();
        Bundle bundle = (Bundle) parcelable;
        this.tagsTextColor = bundle.getInt("tagsTextColor", this.tagsTextColor);
        int restoreValue = bundle.getInt("tagsBackground", this.tagsBackground);
        this.tagsBackground = restoreValue;
        this.defaultTagsTextSize = bundle.getFloat("tagsTextSize", this.defaultTagsTextSize);
        int leftDrawable = bundle.getInt("leftDrawable", this.closeDrawableLeft);
        this.closeDrawableLeft = leftDrawable;
        if (leftDrawable != 0) {
            this.tagsDrawable = ContextCompat.getDrawable(context, leftDrawable);
        }
        int rightDrawable = bundle.getInt("rightDrawable", this.closeDrawableRight);
        this.closeDrawableRight = rightDrawable;
        if (rightDrawable != 0) {
            this.tagsEditTextDrawable = ContextCompat.getDrawable(context, rightDrawable);
        }
        this.defaultTagsCloseImagePadding = bundle.getInt("drawablePadding", this.defaultTagsCloseImagePadding);
        this.tagsWithSpacesEnabled = bundle.getBoolean("allowSpacesInTags", this.tagsWithSpacesEnabled);
        this.lastString = bundle.getString("lastString");
        Parcelable[] parcelableArray = bundle.getParcelableArray("tags");
        if (parcelableArray != null) {
            Tag[] tagArr = new Tag[parcelableArray.length];
            System.arraycopy(parcelableArray, 0, tagArr, 0, parcelableArray.length);
            ArrayList<Tag> arrayList = new ArrayList<>();
            this.tagList = arrayList;
            Collections.addAll(arrayList, tagArr);
            populateTagsFromList(this.tagList);
            this.textWatcher.afterTextChanged(getText());
        }
        Parcelable superState = bundle.getParcelable("superState");
        this.tagsEditTextFlag = true;
        super.onRestoreInstanceState(superState);
        this.tagsEditTextFlag = false;
        String string = bundle.getString("underConstructionTag");
        if (TextUtils.isEmpty(string)) {
            return;
        }
        getText().append((CharSequence) string);
    }

    @Override
    public Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable("superState", super.onSaveInstanceState());
        Tag[] tagArr = new Tag[this.tagList.size()];
        this.tagList.toArray(tagArr);
        bundle.putParcelableArray("tags", tagArr);
        bundle.putString("lastString", this.lastString);
        bundle.putString("underConstructionTag", formatText(getText().toString()));
        bundle.putInt("tagsTextColor", this.tagsTextColor);
        bundle.putInt("tagsBackground", this.tagsBackground);
        bundle.putFloat("tagsTextSize", this.defaultTagsTextSize);
        bundle.putInt("leftDrawable", this.closeDrawableLeft);
        bundle.putInt("rightDrawable", this.closeDrawableRight);
        bundle.putInt("drawablePadding", this.defaultTagsCloseImagePadding);
        bundle.putBoolean("allowSpacesInTags", this.tagsWithSpacesEnabled);
        return bundle;
    }

    @Override
    protected void onSelectionChanged(int selectionStart, int selectionEnd) {
        if (getText() != null) {
            setSelection(getText().length());
        } else {
            super.onSelectionChanged(selectionStart, selectionEnd);
        }
    }

    public void setCloseDrawableLeft(int leftValue) {
        this.tagsDrawable = ContextCompat.getDrawable(getContext(), leftValue);
        this.closeDrawableLeft = leftValue;
        setTags(createTextsFromList(this.tagsTagImageSpanList));
    }

    public void setCloseDrawablePadding(int paddingValue) {
        this.defaultTagsCloseImagePadding = (getContext()).getResources().getDimensionPixelSize(paddingValue);
        setTags(createTextsFromList(this.tagsTagImageSpanList));
    }

    public void setCloseDrawableRight(int rightValue) {
        this.tagsEditTextDrawable = ContextCompat.getDrawable(getContext(), rightValue);
        this.closeDrawableRight = rightValue;
        setTags(createTextsFromList(this.tagsTagImageSpanList));
    }

    public void setRemoved(boolean removedFlag) {
        this.removed = removedFlag;
    }

    public void setSeparator(String separatorText) {
        this.separator = separatorText;
    }

    public void setTags(CharSequence... charSequenceArr) {
        this.tagsTagImageSpanList.clear();
        this.tagList.clear();
        int length = charSequenceArr != null ? charSequenceArr.length : 0;
        int currentOffset = 0;
        for (int index = 0; index < length; index++) {
            Tag tag = new Tag();
            tag.setTagSize(index);
            tag.setTagIndex(currentOffset);
            String tagsText = this.tagsWithSpacesEnabled ? charSequenceArr[index].toString().trim() : charSequenceArr[index].toString().replaceAll(" ", "");
            tag.setTagText(tagsText);
            tag.setTagFlag(true);
            this.tagList.add(tag);
            currentOffset += tagsText.length() + 1;
        }
        populateTagsFromList(this.tagList);
        this.textWatcher.afterTextChanged(getText());
    }

    public void setTagsBackground(int backgroundResId) {
        this.tagsBackground = backgroundResId;
        setTags(createTextsFromList(this.tagsTagImageSpanList));
    }

    public void setTagsListener(Callback tagAddedCallback) {
        this.tagsListener = tagAddedCallback;
    }

    public void setTagsTextColor(int currentOffset) {
        this.tagsTextColor = calculateContext(getContext(), currentOffset);
        setTags(createTextsFromList(this.tagsTagImageSpanList));
    }

    public void setTagsTextSize(int currentOffset) {
        this.defaultTagsTextSize = (getContext()).getResources().getDimension(currentOffset);
        setTags(createTextsFromList(this.tagsTagImageSpanList));
    }

    public void setTagsWithSpacesEnabled(boolean spacesEnabled) {
        this.tagsWithSpacesEnabled = spacesEnabled;
        setTags(createTextsFromList(this.tagsTagImageSpanList));
    }

    @Override
    public void setText(CharSequence charSequence, TextView.BufferType bufferType) {
        if (this.tagsEditTextFlag) {
            return;
        }
        if (TextUtils.isEmpty(charSequence)) {
            super.setText(charSequence, bufferType);
            return;
        }
        boolean spacesEnabled = this.tagsWithSpacesEnabled;
        String string = charSequence.toString();
        String tagsEditText = spacesEnabled ? string.trim() : string.replaceAll(" ", "");
        if (this.tagList.isEmpty()) {
            Tag tag = new Tag();
            tag.setTagSize(0);
            tag.setTagIndex(0);
            tag.setTagText(tagsEditText);
            tag.setTagColor(R.color.red);
            tag.setTagFlag(true);
            this.tagList.add(tag);
        } else {
            int size = this.tagList.size();
            Tag tagsEditTextTag = this.tagList.get(size - 1);
            if (tagsEditTextTag.isTagFlag()) {
                Tag selectedTag = new Tag();
                selectedTag.setTagSize(size);
                selectedTag.setTagIndex(tagsEditTextTag.getTagIndex() + tagsEditTextTag.getTagText().length() + 1);
                selectedTag.setTagText(tagsEditText);
                selectedTag.setTagColor(R.color.red);
                selectedTag.setTagFlag(true);
                this.tagList.add(selectedTag);
            } else {
                tagsEditTextTag.setTagText(tagsEditText);
                tagsEditTextTag.setTagFlag(true);
            }
        }
        populateTagsFromList(this.tagList);
        this.textWatcher.afterTextChanged(getText());
    }

    public void setTags(String[] tagTextArray) {
        this.tagsTagImageSpanList.clear();
        this.tagList.clear();
        int length = tagTextArray != null ? tagTextArray.length : 0;
        int currentOffset = 0;
        for (int index = 0; index < length; index++) {
            Tag tag = new Tag();
            tag.setTagSize(index);
            tag.setTagIndex(currentOffset);
            String tagsText = this.tagsWithSpacesEnabled ? tagTextArray[index].trim() : tagTextArray[index].replaceAll(" ", "");
            tag.setTagText(tagsText);
            tag.setTagFlag(true);
            this.tagList.add(tag);
            currentOffset += tagsText.length() + 1;
        }
        populateTagsFromList(this.tagList);
        this.textWatcher.afterTextChanged(getText());
    }

    public void setTags(List<String> list) {
        this.tagsTagImageSpanList.clear();
        this.tagList.clear();
        int size = list != null ? list.size() : 0;
        int length = 0;
        for (int index = 0; index < size; index++) {
            Tag tag = new Tag();
            tag.setTagSize(index);
            tag.setTagIndex(length);
            String tagsText = this.tagsWithSpacesEnabled ? list.get(index).trim() : list.get(index).replaceAll(" ", "");
            tag.setTagText(tagsText);
            tag.setTagFlag(true);
            this.tagList.add(tag);
            length += tagsText.length() + 1;
        }
        populateTagsFromList(this.tagList);
        this.textWatcher.afterTextChanged(getText());
    }
}
