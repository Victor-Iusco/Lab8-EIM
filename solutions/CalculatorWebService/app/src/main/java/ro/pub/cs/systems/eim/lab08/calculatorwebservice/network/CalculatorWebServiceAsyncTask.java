package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.TextView;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.FormBody;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import ro.pub.cs.systems.eim.lab08.calculatorwebservice.data.OperationsDatabaseHelper;
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants;

public class CalculatorWebServiceAsyncTask {

    private static final ExecutorService EXECUTOR_SERVICE = Executors.newCachedThreadPool();

    private static final class MainHandlerHolder {
        private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    }

    private final WeakReference<TextView> resultTextViewReference;
    private final WeakReference<Context> contextReference;

    public CalculatorWebServiceAsyncTask(TextView resultTextView, Context context) {
        this.resultTextViewReference = new WeakReference<>(resultTextView);
        this.contextReference = new WeakReference<>(context.getApplicationContext());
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
        String methodName = (method == Constants.GET_OPERATION) ? "GET" : "POST";

        if (operator1 == null || operator1.isEmpty() || operator2 == null || operator2.isEmpty()) {
            return Constants.ERROR_MESSAGE_EMPTY;
        }

        OkHttpClient client = new OkHttpClient();
        Request request = null;

        switch (method) {
            case Constants.GET_OPERATION:
                HttpUrl getUrl = HttpUrl.get(Constants.GET_WEB_SERVICE_ADDRESS)
                        .newBuilder()
                        .addQueryParameter(Constants.OPERATION_ATTRIBUTE, operation)
                        .addQueryParameter(Constants.OPERATOR1_ATTRIBUTE, operator1)
                        .addQueryParameter(Constants.OPERATOR2_ATTRIBUTE, operator2)
                        .build();
                request = new Request.Builder()
                        .url(getUrl)
                        .build();
                break;
            case Constants.POST_OPERATION:
                RequestBody postBody = new FormBody.Builder()
                        .add(Constants.OPERATION_ATTRIBUTE, operation)
                        .add(Constants.OPERATOR1_ATTRIBUTE, operator1)
                        .add(Constants.OPERATOR2_ATTRIBUTE, operator2)
                        .build();

                request = new Request.Builder()
                        .url(Constants.POST_WEB_SERVICE_ADDRESS)
                        .post(postBody)
                        .build();
                break;
            default:
                return "Error: Invalid method selected.";
        }

        try (Response response = client.newCall(request).execute()) {
            String result;
            if (response.isSuccessful()) {
                result = response.body().string();
            } else {
                result = "Error: " + response.code() + " " + response.message();
            }

            saveOperation(operator1, operator2, operation, methodName, result);
            return result;
        } catch (IOException e) {
            Log.e(Constants.TAG, "OkHttp request failed: " + e.getMessage());
            String errorMessage = "Error: " + e.getMessage();
            saveOperation(operator1, operator2, operation, methodName, errorMessage);
            return errorMessage;
        }
    }

    private void saveOperation(String operator1, String operator2, String operation, String methodName, String result) {
        Context context = contextReference.get();
        if (context != null) {
            try (OperationsDatabaseHelper dbHelper = new OperationsDatabaseHelper(context)) {
                dbHelper.insertOperation(operator1, operator2, operation, methodName, result);
            } catch (Exception e) {
                Log.e(Constants.TAG, "Failed to save operation to database: " + e.getMessage());
            }
        }
    }

    protected void onPostExecute(String result) {
        TextView resultTextView = resultTextViewReference.get();
        if (resultTextView != null) {
            resultTextView.setText(result);
        }
    }
}
