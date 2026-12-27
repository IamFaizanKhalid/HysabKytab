package com.iamfaizankhalid.hysabkytab.dialogs;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.components.TagsEditText;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.orm.SugarRecord;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class TagDialog extends DialogFragment {
    public static TagDialog dialog;

    private TagsEditText.Callback tagCallback;
    private TagsEditText editText;
    private TagsEditText tagSuggestionEditText;
    private TextView textView;
    private TextView suggestionTextView;
    private long categoryId = 0;
    private int expenseType = 0;
    private String[] tagTextArray;
    private ImageView imageView;

    class TagAddedCallback implements TagsEditText.Callback {
        TagAddedCallback() {
        }

        @Override
        public void onTagsChanged(Collection<String> collection) {
        }

        @Override
        public void onTagAdded() {
        }

        @Override
        public void onTagClicked(String source) {
            List<String> tags = TagDialog.this.editText.getTags();
            tags.add(source);
            TagDialog.this.editText.setTags((String[]) tags.toArray(new String[tags.size()]));
        }
    }



    @SuppressLint({"ValidFragment"})
    public TagDialog(TagsEditText.Callback tagValue) {
        this.tagCallback = tagValue;
        dialog = this;
    }

    public boolean checkArrayList(ArrayList<String> arrayList, String tag) {
        for (int index = 0; index < arrayList.size(); index++) {
            if (arrayList.get(index).replaceAll(",", "").trim().toLowerCase().equalsIgnoreCase(tag.toLowerCase()) || arrayList.contains(tag)) {
                return false;
            }
        }
        return true;
    }

    private void isExpense() {
        if (getArguments() != null) {
            this.expenseType = getArguments().getInt("isExpense", 0);
            this.categoryId = getArguments().getLong("category_id", 0L);
            this.tagTextArray = getArguments().getStringArray("tags");
        }
    }

    private void hasValue(ArrayList<String> arrayList) {
        ArrayList<String> list = new ArrayList<>();
        List<Hkb_voucher> listFindWithQuery = SugarRecord.findWithQuery(Hkb_voucher.class, "SELECT * FROM hkbvoucher where active =  1 and tag is not null order by vchdate desc limit 10", new String[0]);
        for (int index = 0; index < listFindWithQuery.size(); index++) {
            Hkb_voucher voucher = listFindWithQuery.get(index);
            if (voucher.getTag().contains("`")) {
                String[] textarray = voucher.getTag().split("`");
                for (int tagValue = 0; tagValue < textarray.length; tagValue++) {
                    int currentTagIndex = tagValue;
                    getActivity().runOnUiThread(() -> {
                        if (TagDialog.this.checkArrayList(list, textarray[currentTagIndex])) {
                            list.add(textarray[currentTagIndex]);
                        }
                    });
                }
            } else {
                int currentIndex = index;
                getActivity().runOnUiThread(() -> {
                    Hkb_voucher selectedVoucher = listFindWithQuery.get(currentIndex);
                    if (TagDialog.this.checkArrayList(list, selectedVoucher.getTag())) {
                        list.add(selectedVoucher.getTag());
                    }
                });
            }
        }
        list.addAll(arrayList);
        this.tagSuggestionEditText.setTags(list);
    }

    private void setEditText(View viewInflate) {
        this.editText = (TagsEditText) viewInflate.findViewById(R.id.et_tag);
        this.tagSuggestionEditText = (TagsEditText) viewInflate.findViewById(R.id.et_tag_suggestion);
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_apply);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.suggestionTextView = (TextView) viewInflate.findViewById(R.id.txt_suggestion);
    }

    private void loadExistingTags() {
        Hkb_category category = (Hkb_category) SugarRecord.findById(Hkb_category.class, Long.valueOf(this.categoryId));
        String tagText = category == null ? null : category.getFlex3();
        if (tagText == null) {
            hasValue(new ArrayList<>());
        } else {
            ArrayList<String> arrayList = new ArrayList<>(Arrays.asList(tagText.split("~")));
            for (int index = 0; index < arrayList.size(); index++) {
                try {
                    for (int tagValue = 0; tagValue < this.tagTextArray.length; tagValue++) {
                        if (arrayList.get(index).equalsIgnoreCase(this.tagTextArray[tagValue])) {
                            arrayList.remove(this.tagTextArray[tagValue]);
                        }
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
            this.tagSuggestionEditText.setTags(arrayList);
            hasValue(arrayList);
        }
        if (this.expenseType > 1) {
            this.suggestionTextView.setVisibility(View.GONE);
        }
        this.editText.setTags(this.tagTextArray);
    }

    private void setupTagInputListener() {
        this.tagSuggestionEditText.setTagsListener(new TagAddedCallback());
    }

    private void setupClickListeners() {
        this.textView.setOnClickListener(clickedView -> {
            if (this.editText.getTags().size() == 0 && this.editText.getText().toString().length() > 2) {
                this.editText.setTags(this.editText.getText().toString());
            }
            this.tagCallback.onTagsChanged(this.editText.getTags());
            getDialog().dismiss();
        });
        this.imageView.setOnClickListener(clickedView -> getDialog().dismiss());
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_tag, viewGroup, false);
        isExpense();
        setEditText(viewInflate);
        loadExistingTags();
        setupTagInputListener();
        setupClickListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }

    public TagDialog() {
    }
}
