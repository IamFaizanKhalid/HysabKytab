package com.iamfaizankhalid.hysabkytab.helper;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

/**
 * Local-only image helper. Remote URLs are intentionally ignored because the app
 * no longer performs network requests.
 */
public final class ImageCompat {
    private ImageCompat() {
    }

    public static Request createRequestFromContext(Context context) {
        return new Request(context);
    }

    public static Request createRequestForContext(Context context) {
        return new Request(context);
    }

    public static final class Options {
        int placeholder;

        public Options getThis() {
            return this;
        }

        public Options createOptionsFromValue(int placeholder) {
            this.placeholder = placeholder;
            return this;
        }
    }

    public static class Request {
        private final Context context;
        private int resource;
        private byte[] bytes;
        private int placeholder;

        Request(Context context) {
            this.context = context;
        }

        public Request getRequest() {
            return this;
        }

        public Request createRequestFromValue(Integer resource) {
            this.resource = resource == null ? 0 : resource.intValue();
            return this;
        }

        public Request createRequestFromText(String ignoredUrl) {
            this.resource = 0;
            this.bytes = null;
            return this;
        }

        public Request createRequestFromValues(byte[] bytes) {
            this.bytes = bytes;
            this.resource = 0;
            return this;
        }

        public Request createEmptyRequest(String ignoredUrl) {
            return createRequestFromText(ignoredUrl);
        }

        public Request setPlaceholder(int placeholder) {
            this.placeholder = placeholder;
            return this;
        }

        public Request createRequestFromOptions(Options options) {
            if (options != null && options.placeholder != 0) {
                this.placeholder = options.placeholder;
            }
            return this;
        }

        public Request createRequestFromObject(Object ignoredStrategy) {
            return this;
        }

        public Request createRequestFromState(boolean ignored) {
            return this;
        }

        public Request getSelf() {
            return this;
        }

        public void loadInto(ImageView imageview) {
            if (imageview == null) {
                return;
            }
            if (bytes != null && bytes.length > 0) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bitmap != null) {
                    imageview.setImageBitmap(bitmap);
                    return;
                }
            }
            if (resource != 0) {
                imageview.setImageResource(resource);
            } else if (placeholder != 0) {
                imageview.setImageResource(placeholder);
            }
        }

        public void deliverToTarget(Target target) {
            if (target != null) {
                target.onResourceLoaded(null, null);
            }
        }
    }

    public static abstract class Target<T extends Drawable> {
        public void applyDrawable(Drawable drawable) {
        }

        public abstract void onResourceLoaded(T resource, Object transition);
    }
}
