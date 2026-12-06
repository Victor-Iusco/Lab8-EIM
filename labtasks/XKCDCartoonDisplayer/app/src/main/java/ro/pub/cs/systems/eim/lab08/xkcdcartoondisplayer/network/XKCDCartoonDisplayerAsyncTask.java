package ro.pub.cs.systems.eim.lab08.xkcdcartoondisplayer.network;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ro.pub.cs.systems.eim.lab08.xkcdcartoondisplayer.entities.XKCDCartoonInformation;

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
        XKCDCartoonInformation xkcdCartoonInformation = new XKCDCartoonInformation();

        // TODO exercise 5a)
        // 1. obtain the content of the web page (whose Internet address is stored in urls[0])
        // - create an instance of an OkHttpClient object
        // - create an instance of a Request object
        // - execute the request, thus obtaining the web page source code

        // 2. parse the web page source code
        // - cartoon title: get the tag whose id equals "ctitle"
        // - cartoon url
        //   * get the first tag whose id equals "comic"
        //   * get the embedded <img> tag
        //   * get the value of the attribute "src"
        //   * prepend the protocol: "https:"
        // - cartoon bitmap
        //   * create the Request object for the cartoon URL
        //   * execute the request and obtain the Response object
        //   * get the bitmap from the response body stream using BitmapFactory.decodeStream()
        // - previous cartoon address
        //   * get the first tag whose rel attribute equals "prev"
        //   * get the href attribute of the tag
        //   * prepend the value with the base url: https://www.xkcd.com
        // - next cartoon address
        //   * get the first tag whose rel attribute equals "next"
        //   * get the href attribute of the tag
        //   * prepend the value with the base url: https://www.xkcd.com

        return xkcdCartoonInformation;
    }

    protected void onPostExecute(final XKCDCartoonInformation xkcdCartoonInformation) {

        // TODO exercise 5b)
        // map each member of xkcdCartoonInformation object to the corresponding widget
        // cartoonTitle -> xkcdCartoonTitleTextView
        // cartoonBitmap -> xkcdCartoonImageView
        // cartoonUrl -> xkcdCartoonUrlTextView
        // previousCartoonUrl, nextCartoonUrl -> set XKCDCartoonButtonClickListener for previousButton, nextButton

    }

}
