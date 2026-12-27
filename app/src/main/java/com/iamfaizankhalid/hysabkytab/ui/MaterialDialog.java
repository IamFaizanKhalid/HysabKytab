package com.iamfaizankhalid.hysabkytab.ui;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Arrays;
import java.util.List;

/**
 * Small compatibility facade over AppCompat AlertDialog for the dialog call sites
 * retained from the legacy UI. It has no dependency on the removed bundled library.
 */
public class MaterialDialog {
    public interface Callback {
        void onDialogAction(MaterialDialog materialDialog, DialogAction action);
    }

    public interface MaterialDialogItemCallback {
        boolean checkMaterialDialog(MaterialDialog materialDialog, View materialView, int position, CharSequence materialText);
    }

    private final AlertDialog dialog;
    private final RecyclerView recyclerView;
    private final MaterialDialogItemCallback itemCallback;
    private int selectedIndex = -1;
    private Callback positiveCallback;
    private Callback negativeCallback;
    private Callback neutralCallback;

    private MaterialDialog(AlertDialog dialog, RecyclerView recyclerView, List<CharSequence> textlist, MaterialDialogItemCallback itemCallback) {
        this.dialog = dialog;
        this.recyclerView = recyclerView;
        this.itemCallback = itemCallback;
    }

    public void show() {
        dialog.show();
    }

    public void dismiss() {
        dialog.dismiss();
    }

    public boolean isShowing() {
        return dialog.isShowing();
    }

    public View findViewById(int id) {
        return dialog.findViewById(id);
    }

    public RecyclerView getRecyclerView() {
        return recyclerView;
    }

    public int getSelectedIndex() {
        return selectedIndex < 0 ? 0 : selectedIndex;
    }

    public Button createButtonFromDialogAction(DialogAction action) {
        switch (action) {
            case NEGATIVE:
                return dialog.getButton(DialogInterface.BUTTON_NEGATIVE);
            case NEUTRAL:
                return dialog.getButton(DialogInterface.BUTTON_NEUTRAL);
            case POSITIVE:
            default:
                return dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        }
    }

    public static class MaterialDialogBuilder {
        private final Context context;
        private CharSequence title;
        private CharSequence content;
        private CharSequence positiveText;
        private CharSequence negativeText;
        private CharSequence neutralText;
        private Callback positiveCallback;
        private Callback negativeCallback;
        private Callback neutralCallback;
        private MaterialDialogItemCallback itemCallback;
        private int selected = -1;
        private CharSequence[] materialTextArray;
        private int viewLayout;
        private View customView;
        private RecyclerView.Adapter<?> adapter;
        private RecyclerView.LayoutManager layoutManager;

        public MaterialDialogBuilder(Context context) {
            this.context = context;
        }

        public MaterialDialogBuilder setTitle(CharSequence title) {
            this.title = title;
            return this;
        }

        public MaterialDialogBuilder setContent(CharSequence content) {
            this.content = content;
            return this;
        }

        public MaterialDialogBuilder setPositiveText(CharSequence yes) {
            this.positiveText = yes;
            return this;
        }

        public MaterialDialogBuilder setNegativeText(CharSequence cancel) {
            this.negativeText = cancel;
            return this;
        }

        public MaterialDialogBuilder setNeutralText(CharSequence materialDialogBuilderText) {
            this.neutralText = materialDialogBuilderText;
            return this;
        }

        public MaterialDialogBuilder setNegativeTextRes(int resId) {
            this.negativeText = context.getText(resId);
            return this;
        }

        public MaterialDialogBuilder setPositiveCallback(Callback forgotPasscodeDialogCallback) {
            this.positiveCallback = forgotPasscodeDialogCallback;
            return this;
        }

        public MaterialDialogBuilder setNegativeCallback(Callback travelModeEnableCallback) {
            this.negativeCallback = travelModeEnableCallback;
            return this;
        }

        public MaterialDialogBuilder setNeutralCallback(Callback resetTravelModeCallback) {
            this.neutralCallback = resetTravelModeCallback;
            return this;
        }

        public MaterialDialogBuilder setLayoutRes(int layoutRes, boolean ignored) {
            this.viewLayout = layoutRes;
            return this;
        }

        public MaterialDialogBuilder setCustomView(View materialDialogBuilderView, boolean ignored) {
            this.customView = materialDialogBuilderView;
            return this;
        }

        public MaterialDialogBuilder setAdapter(RecyclerView.Adapter<?> adapter, RecyclerView.LayoutManager layoutManager) {
            this.adapter = adapter;
            this.layoutManager = layoutManager;
            return this;
        }

        public MaterialDialogBuilder setItems(CharSequence... settingsTextArray) {
            this.materialTextArray = settingsTextArray;
            this.selected = -1;
            return this;
        }

        public MaterialDialogBuilder setItemsRes(int[] materialDialogBuilderValueArray) {
            return this;
        }

        public MaterialDialogBuilder setSelectedItem(int selected, MaterialDialogItemCallback settingOptionSelectionCallback) {
            this.selected = selected;
            this.itemCallback = settingOptionSelectionCallback;
            return this;
        }

        public MaterialDialogBuilder setAccentColor(int color) {
            return this;
        }

        public MaterialDialogBuilder setTypefaces(Typeface titleTypeface, Typeface contentTypeface) {
            return this;
        }

        public MaterialDialog getMaterialDialog() {
            MaterialDialog materialMaterialDialog = showDialog();
            materialMaterialDialog.show();
            return materialMaterialDialog;
        }

        public MaterialDialog showDialog() {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            RecyclerView recyclerView = null;
            if (title != null) {
                builder.setTitle(title);
            }
            if (content != null) {
                builder.setMessage(content);
            }
            if (adapter != null) {
                recyclerView = new RecyclerView(context);
                recyclerView.setLayoutManager(layoutManager != null ? layoutManager : new LinearLayoutManager(context));
                recyclerView.setAdapter(adapter);
                builder.setView(recyclerView);
            } else if (viewLayout != 0) {
                builder.setView(LayoutInflater.from(context).inflate(viewLayout, null, false));
            } else if (customView != null) {
                builder.setView(customView);
            } else if (materialTextArray != null) {
                final RecyclerView listView = recyclerView;
                builder.setSingleChoiceItems(materialTextArray, selected, (dialog, which) -> {
                    this.selected = which;
                    if (itemCallback != null) {
                        itemCallback.checkMaterialDialog(buildHandle((AlertDialog) dialog, listView, materialTextArray), null, which, materialTextArray[which]);
                    }
                });
            }
            final MaterialDialog[] holder = new MaterialDialog[1];
            if (positiveText != null) {
                builder.setPositiveButton(positiveText, null);
            }
            if (negativeText != null) {
                builder.setNegativeButton(negativeText, null);
            }
            if (neutralText != null) {
                builder.setNeutralButton(neutralText, null);
            }
            final AlertDialog alertDialog = builder.create();
            final CharSequence[] itemArray = materialTextArray;
            holder[0] = new MaterialDialog(alertDialog, recyclerView, itemArray == null ? null : Arrays.asList(itemArray), itemCallback) {
            };
            // Replace the placeholder final holder contents after listeners are attached.
            final MaterialDialog materialDialog = new MaterialDialog(alertDialog, recyclerView, itemArray == null ? null : Arrays.asList(itemArray), itemCallback);
            // Copy callbacks/selected into the real instance.
            materialDialog.positiveCallback = positiveCallback;
            materialDialog.negativeCallback = negativeCallback;
            materialDialog.neutralCallback = neutralCallback;
            materialDialog.selectedIndex = selected;
            if (positiveText != null) {
                alertDialog.setOnShowListener(dialog -> {
                    Button positive = alertDialog.getButton(DialogInterface.BUTTON_POSITIVE);
                    if (positive != null) {
                        positive.setOnClickListener(materialView -> {
                            if (materialDialog.positiveCallback != null) {
                                materialDialog.positiveCallback.onDialogAction(materialDialog, DialogAction.POSITIVE);
                            }
                            if (alertDialog.isShowing()) {
                                alertDialog.dismiss();
                            }
                        });
                    }
                    Button negative = alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
                    if (negative != null) {
                        negative.setOnClickListener(materialDialogBuilderView -> {
                            if (materialDialog.negativeCallback != null) {
                                materialDialog.negativeCallback.onDialogAction(materialDialog, DialogAction.NEGATIVE);
                            }
                            if (alertDialog.isShowing()) {
                                alertDialog.dismiss();
                            }
                        });
                    }
                    Button neutral = alertDialog.getButton(DialogInterface.BUTTON_NEUTRAL);
                    if (neutral != null) {
                        neutral.setOnClickListener(materialValue -> {
                            if (materialDialog.neutralCallback != null) {
                                materialDialog.neutralCallback.onDialogAction(materialDialog, DialogAction.NEUTRAL);
                            }
                            if (alertDialog.isShowing()) {
                                alertDialog.dismiss();
                            }
                        });
                    }
                });
            }
            return materialDialog;
        }

        private MaterialDialog buildHandle(AlertDialog dialog, RecyclerView recyclerView, CharSequence[] buildTextArray) {
            MaterialDialog handle = new MaterialDialog(dialog, recyclerView, Arrays.asList(buildTextArray), itemCallback);
            handle.selectedIndex = selected;
            return handle;
        }
    }
}
