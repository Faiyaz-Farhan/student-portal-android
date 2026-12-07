package com.studentportal.android.ui.common;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.studentportal.android.R;

import java.util.List;

public final class UiHelpers {
    private UiHelpers() {}

    public static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    public static TextView addSectionTitle(LinearLayout parent, String text) {
        Context ctx = parent.getContext();
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(16f);
        tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        tv.setTextColor(ContextCompat.getColor(ctx, R.color.primary));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(ctx, 8), 0, dp(ctx, 8));
        tv.setLayoutParams(lp);
        parent.addView(tv);
        return tv;
    }

    public static MaterialCardView addInfoCard(LinearLayout parent, String title, String body) {
        Context ctx = parent.getContext();
        MaterialCardView card = (MaterialCardView) LayoutInflater.from(ctx)
                .inflate(R.layout.item_portal_card, parent, false);
        TextView tvTitle = card.findViewById(R.id.tvCardTitle);
        TextView tvBody = card.findViewById(R.id.tvCardBody);
        tvTitle.setText(title);
        if (body == null || body.isEmpty()) {
            tvBody.setVisibility(View.GONE);
        } else {
            tvBody.setText(body);
        }
        parent.addView(card);
        return card;
    }

    public static MaterialCardView addEmptyCard(LinearLayout parent, String message) {
        return addInfoCard(parent, message, "");
    }

    public static LinearLayout addFormCard(LinearLayout parent, String title) {
        Context ctx = parent.getContext();
        MaterialCardView card = new MaterialCardView(ctx);
        card.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.surface));
        card.setRadius(dp(ctx, 14));
        card.setStrokeColor(ContextCompat.getColor(ctx, R.color.border));
        card.setStrokeWidth(dp(ctx, 1));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.setMargins(0, 0, 0, dp(ctx, 12));
        card.setLayoutParams(clp);

        LinearLayout inner = new LinearLayout(ctx);
        inner.setOrientation(LinearLayout.VERTICAL);
        int p = dp(ctx, 16);
        inner.setPadding(p, p, p, p);

        if (title != null && !title.isEmpty()) {
            TextView tv = new TextView(ctx);
            tv.setText(title);
            tv.setTextSize(16f);
            tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
            tv.setTextColor(ContextCompat.getColor(ctx, R.color.primary));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            tlp.setMargins(0, 0, 0, dp(ctx, 8));
            tv.setLayoutParams(tlp);
            inner.addView(tv);
        }

        card.addView(inner);
        parent.addView(card);
        return inner;
    }

    public static EditText addInput(LinearLayout parent, String hint, String initialValue, int inputType) {
        Context ctx = parent.getContext();
        TextInputLayout til = new TextInputLayout(ctx);
        til.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        til.setHint(hint);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(ctx, 10));
        til.setLayoutParams(lp);

        TextInputEditText et = new TextInputEditText(til.getContext());
        et.setInputType(inputType);
        if (initialValue != null) et.setText(initialValue);
        til.addView(et);
        parent.addView(til);
        return et;
    }

    public static <T> Spinner addSpinner(LinearLayout parent, String label, List<T> items) {
        Context ctx = parent.getContext();
        if (label != null && !label.isEmpty()) {
            TextView tv = new TextView(ctx);
            tv.setText(label);
            tv.setTextSize(12f);
            tv.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
            parent.addView(tv);
        }
        Spinner spinner = new Spinner(ctx);
        ArrayAdapter<T> adapter = new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(ctx, 2), 0, dp(ctx, 10));
        spinner.setLayoutParams(lp);
        parent.addView(spinner);
        return spinner;
    }

    public static MaterialButton addButton(LinearLayout parent, String text, int bgColorRes, View.OnClickListener onClick) {
        Context ctx = parent.getContext();
        MaterialButton btn = new MaterialButton(ctx);
        btn.setText(text);
        btn.setBackgroundTintList(ContextCompat.getColorStateList(ctx, bgColorRes));
        btn.setCornerRadius(dp(ctx, 10));
        btn.setMinHeight(dp(ctx, 44));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(ctx, 4), 0, 0);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(onClick);
        parent.addView(btn);
        return btn;
    }
}
