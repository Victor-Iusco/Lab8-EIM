package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.TextView;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants;

public class QuotesAsyncTask {

    private static final ExecutorService EXECUTOR_SERVICE = Executors.newCachedThreadPool();

    private static final class MainHandlerHolder {
        private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    }

    private final WeakReference<TextView> quoteTextViewReference;

    public QuotesAsyncTask(TextView quoteTextView) {
        this.quoteTextViewReference = new WeakReference<>(quoteTextView);
    }

    public void execute(int... params) {
        EXECUTOR_SERVICE.execute(() -> {
            String result = doInBackground(params);
            MainHandlerHolder.MAIN_HANDLER.post(() -> onPostExecute(result));
        });
    }

    protected String doInBackground(int... params) {
        int quoteIndex = params.length > 0 ? params[0] : 0;
        OkHttpClient client = new OkHttpClient();

        try {
            String quote = fetchQuote(client, quoteIndex);
            if (quote != null) {
                return quote;
            }
            String fallbackQuote = fetchQuote(client, 0);
            return fallbackQuote != null ? fallbackQuote : "No quotes available";
        } catch (IOException | JSONException e) {
            Log.e(Constants.TAG, "Quotes request failed: " + e.getMessage());
            return "Error: " + e.getMessage();
        }
    }

    private String fetchQuote(OkHttpClient client, int quoteIndex) throws IOException, JSONException {
        String url = "https://dummyjson.com/quotes?skip=" + quoteIndex + "&limit=1";
        Request request = new Request.Builder()
                .url(url)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException(response.code() + " " + response.message());
            }
            JSONObject jsonObject = new JSONObject(response.body().string());
            JSONArray quotesArray = jsonObject.getJSONArray("quotes");
            if (quotesArray.length() > 0) {
                JSONObject quote = quotesArray.getJSONObject(0);
                String quoteText = quote.getString("quote");
                String quoteAuthor = quote.getString("author");
                return "\"" + quoteText + "\"\n\n- " + quoteAuthor;
            }
            return null;
        }
    }

    protected void onPostExecute(String result) {
        TextView quoteTextView = quoteTextViewReference.get();
        if (quoteTextView != null) {
            quoteTextView.setText(result);
        }
    }
}
