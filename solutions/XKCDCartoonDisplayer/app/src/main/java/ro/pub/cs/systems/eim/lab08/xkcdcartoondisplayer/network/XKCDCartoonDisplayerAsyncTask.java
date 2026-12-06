package ro.pub.cs.systems.eim.lab08.xkcdcartoondisplayer.network;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import ro.pub.cs.systems.eim.lab08.xkcdcartoondisplayer.entities.XKCDCartoonInformation;
import ro.pub.cs.systems.eim.lab08.xkcdcartoondisplayer.general.Constants;

public class XKCDCartoonDisplayerAsyncTask {

    private static final ExecutorService EXECUTOR_SERVICE = Executors.newCachedThreadPool();

    private static final class MainHandlerHolder {
        private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    }

    private final WeakReference<TextView> xkcdCartoonTitleTextViewRef;
    private final WeakReference<ImageView> xkcdCartoonImageViewRef;
    private final WeakReference<TextView> xkcdCartoonUrlTextViewRef;
    private final WeakReference<Button> previousButtonRef;
    private final WeakReference<Button> nextButtonRef;

    private class XKCDCartoonButtonClickListener implements View.OnClickListener {
        private final String xkcdComicUrl;

        public XKCDCartoonButtonClickListener(String xkcdComicUrl) {
            this.xkcdComicUrl = xkcdComicUrl;
        }

        @Override
        public void onClick(View view) {
            TextView titleView = xkcdCartoonTitleTextViewRef.get();
            ImageView imageView = xkcdCartoonImageViewRef.get();
            TextView urlView = xkcdCartoonUrlTextViewRef.get();
            Button prevButton = previousButtonRef.get();
            Button nextButton = nextButtonRef.get();
            if (titleView != null && imageView != null && urlView != null && prevButton != null && nextButton != null) {
                new XKCDCartoonDisplayerAsyncTask(titleView, imageView, urlView, prevButton, nextButton)
                        .execute(xkcdComicUrl);
            }
        }
    }

    public XKCDCartoonDisplayerAsyncTask(TextView xkcdCartoonTitleTextView, ImageView xkcdCartoonImageView, TextView xkcdCartoonUrlTextView, Button previousButton, Button nextButton) {
        this.xkcdCartoonTitleTextViewRef = new WeakReference<>(xkcdCartoonTitleTextView);
        this.xkcdCartoonImageViewRef = new WeakReference<>(xkcdCartoonImageView);
        this.xkcdCartoonUrlTextViewRef = new WeakReference<>(xkcdCartoonUrlTextView);
        this.previousButtonRef = new WeakReference<>(previousButton);
        this.nextButtonRef = new WeakReference<>(nextButton);
    }

    public void execute(String... urls) {
        EXECUTOR_SERVICE.execute(() -> {
            XKCDCartoonInformation result = doInBackground(urls);
            MainHandlerHolder.MAIN_HANDLER.post(() -> onPostExecute(result));
        });
    }

    public XKCDCartoonInformation doInBackground(String... urls) {
        if (urls == null || urls.length == 0 || urls[0] == null || urls[0].isEmpty()) {
            return null;
        }
        String initialUrl = urls[0];
        XKCDCartoonInformation xkcdCartoonInformation = new XKCDCartoonInformation();
        OkHttpClient httpClient = new OkHttpClient();

        try {
            // 1. Get the HTML page source
            Request pageRequest = new Request.Builder().url(initialUrl).build();
            String pageSourceCode = null;
            try (Response pageResponse = httpClient.newCall(pageRequest).execute()) {
                if (pageResponse.isSuccessful()) {
                    pageSourceCode = pageResponse.body().string();
                }
            }

            if (pageSourceCode != null) {
                xkcdCartoonInformation = parseCartoonHtml(pageSourceCode);

                String cartoonUrl = xkcdCartoonInformation.getCartoonUrl();
                if (cartoonUrl != null && !cartoonUrl.isEmpty()) {
                    // 4. Download the cartoon image bitmap
                    Request imageRequest = new Request.Builder().url(cartoonUrl).build();
                    try (Response imageResponse = httpClient.newCall(imageRequest).execute()) {
                        if (imageResponse.isSuccessful()) {
                            Bitmap bitmap = BitmapFactory.decodeStream(imageResponse.body().byteStream());
                            xkcdCartoonInformation.setCartoonBitmap(bitmap);
                        }
                    }
                }
            }
        } catch (IOException ioException) {
            Log.e(Constants.TAG, "Failed to load XKCD cartoon", ioException);
        }
        return xkcdCartoonInformation;
    }

    public static XKCDCartoonInformation parseCartoonHtml(String pageSourceCode) {
        XKCDCartoonInformation xkcdCartoonInformation = new XKCDCartoonInformation();
        Document document = Jsoup.parse(pageSourceCode);
        Element htmlTag = document.child(0);

        // 2. Parse cartoon title
        Element divTagIdCtitle = htmlTag.getElementsByAttributeValue(Constants.ID_ATTRIBUTE, Constants.CTITLE_VALUE).first();
        if (divTagIdCtitle != null) {
            xkcdCartoonInformation.setCartoonTitle(divTagIdCtitle.ownText());
        }

        // 3. Parse cartoon image URL
        Element divTagIdComic = htmlTag.getElementsByAttributeValue(Constants.ID_ATTRIBUTE, Constants.COMIC_VALUE).first();
        if (divTagIdComic != null) {
            String cartoonInternetAddress = divTagIdComic.getElementsByTag(Constants.IMG_TAG).attr(Constants.SRC_ATTRIBUTE);
            if (!cartoonInternetAddress.isEmpty()) {
                String cartoonUrl = cartoonInternetAddress.startsWith("//")
                        ? Constants.HTTPS_PROTOCOL + cartoonInternetAddress
                        : cartoonInternetAddress;
                xkcdCartoonInformation.setCartoonUrl(cartoonUrl);
            }
        }

        // 5. Parse previous and next cartoon URLs
        Element aTagRelPrev = htmlTag.getElementsByAttributeValue(Constants.REL_ATTRIBUTE, Constants.PREVIOUS_VALUE).first();
        if (aTagRelPrev != null) {
            String href = aTagRelPrev.attr(Constants.HREF_ATTRIBUTE);
            if (!href.isEmpty() && !"#".equals(href)) {
                String previousCartoonInternetAddress = href.startsWith("http")
                        ? href
                        : Constants.XKCD_INTERNET_ADDRESS + href;
                xkcdCartoonInformation.setPreviousCartoonUrl(previousCartoonInternetAddress);
            }
        }

        Element aTagRelNext = htmlTag.getElementsByAttributeValue(Constants.REL_ATTRIBUTE, Constants.NEXT_VALUE).first();
        if (aTagRelNext != null) {
            String href = aTagRelNext.attr(Constants.HREF_ATTRIBUTE);
            if (!href.isEmpty() && !"#".equals(href)) {
                String nextCartoonInternetAddress = href.startsWith("http")
                        ? href
                        : Constants.XKCD_INTERNET_ADDRESS + href;
                xkcdCartoonInformation.setNextCartoonUrl(nextCartoonInternetAddress);
            }
        }

        return xkcdCartoonInformation;
    }

    protected void onPostExecute(final XKCDCartoonInformation xkcdCartoonInformation) {
        TextView xkcdCartoonTitleTextView = xkcdCartoonTitleTextViewRef.get();
        ImageView xkcdCartoonImageView = xkcdCartoonImageViewRef.get();
        TextView xkcdCartoonUrlTextView = xkcdCartoonUrlTextViewRef.get();
        Button previousButton = previousButtonRef.get();
        Button nextButton = nextButtonRef.get();

        if (xkcdCartoonInformation == null || xkcdCartoonTitleTextView == null) {
            return;
        }

        String cartoonTitle = xkcdCartoonInformation.getCartoonTitle();
        if (cartoonTitle != null) {
            xkcdCartoonTitleTextView.setText(cartoonTitle);
        }

        Bitmap cartoonBitmap = xkcdCartoonInformation.getCartoonBitmap();
        if (cartoonBitmap != null && xkcdCartoonImageView != null) {
            xkcdCartoonImageView.setImageBitmap(cartoonBitmap);
        }

        String cartoonUrl = xkcdCartoonInformation.getCartoonUrl();
        if (cartoonUrl != null && xkcdCartoonUrlTextView != null) {
            xkcdCartoonUrlTextView.setText(cartoonUrl);
        }

        String previousCartoonUrl = xkcdCartoonInformation.getPreviousCartoonUrl();
        if (previousButton != null) {
            if (previousCartoonUrl != null && !previousCartoonUrl.isEmpty()) {
                previousButton.setEnabled(true);
                previousButton.setOnClickListener(new XKCDCartoonButtonClickListener(previousCartoonUrl));
            } else {
                previousButton.setEnabled(false);
                previousButton.setOnClickListener(null);
            }
        }

        String nextCartoonUrl = xkcdCartoonInformation.getNextCartoonUrl();
        if (nextButton != null) {
            if (nextCartoonUrl != null && !nextCartoonUrl.isEmpty()) {
                nextButton.setEnabled(true);
                nextButton.setOnClickListener(new XKCDCartoonButtonClickListener(nextCartoonUrl));
            } else {
                nextButton.setEnabled(false);
                nextButton.setOnClickListener(null);
            }
        }
    }
}
