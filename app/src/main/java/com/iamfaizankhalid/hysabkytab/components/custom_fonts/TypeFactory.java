package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.graphics.Typeface;

public class TypeFactory {


    Typeface typeface;


    Typeface assets;


    Typeface factoryTypeface;


    Typeface typeFactoryTypeface;

    public TypeFactory(Context context) {
        this.typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-Regular.otf");
        this.assets = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-Medium.otf");
        this.factoryTypeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-Black.otf");
        this.typeFactoryTypeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-SemiBold.otf");
    }

    public Typeface getMediumTypeface() {
        return this.assets;
    }

    public Typeface getBlackTypeface() {
        return this.factoryTypeface;
    }

    public Typeface getTypeface() {
        return this.typeface;
    }

    public Typeface getSemiBoldTypeface() {
        return this.typeFactoryTypeface;
    }
}
