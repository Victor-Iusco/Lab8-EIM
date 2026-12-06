package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network;

import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CalculatorWebServiceAsyncTask {

    private static final ExecutorService EXECUTOR_SERVICE = Executors.newCachedThreadPool();

    private static final class MainHandlerHolder {
        private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    }

    private final WeakReference<TextView> resultTextViewReference;

    public CalculatorWebServiceAsyncTask(TextView resultTextView) {
        this.resultTextViewReference = new WeakReference<>(resultTextView);
    }

    public void execute(String... params) {
        EXECUTOR_SERVICE.execute(() -> {
            String result = doInBackground(params);
            MainHandlerHolder.MAIN_HANDLER.post(() -> onPostExecute(result));
        });
    }

    protected String doInBackground(String... params) {
        String operator1 = params[0];
        String operator2 = params[1];
        String operation = params[2];
        int method = Integer.parseInt(params[3]);

        // TODO exercise 2
        // signal missing values through error messages

        // create an OkHttpClient instance

        // get method used for sending request from methodSpinner

        // 1. GET
        // a) build the URL using HttpUrl.Builder (append operation and operators)
        // b) create a Request object using Request.Builder
        // c) execute the request and obtain the Response

        // 2. POST
        // a) build the request body using FormBody.Builder
        // b) create a POST Request object using Request.Builder
        // c) execute the request and obtain the Response

        return null;
    }

    protected void onPostExecute(String result) {
        // display the result in resultTextView using resultTextViewReference.get()
    }

}
