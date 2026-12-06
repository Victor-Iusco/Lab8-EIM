package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.TextView
import java.lang.ref.WeakReference
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.data.OperationsDatabaseHelper
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants

class CalculatorWebServiceAsyncTask(
    resultTextView: TextView,
    context: Context
) {

    private val resultTextViewReference: WeakReference<TextView> = WeakReference(resultTextView)
    private val contextReference: WeakReference<Context> = WeakReference(context.applicationContext)

    fun execute(vararg params: String?) {
        EXECUTOR_SERVICE.execute {
            val result = doInBackground(*params)
            mainHandler.post { onPostExecute(result) }
        }
    }

    protected fun doInBackground(vararg params: String?): String {
        val operator1 = params[0]
        val operator2 = params[1]
        val operation = params[2].orEmpty()
        val method = params[3]?.toInt() ?: 0
        val methodName = if (method == Constants.GET_OPERATION) "GET" else "POST"

        if (operator1.isNullOrEmpty() || operator2.isNullOrEmpty()) {
            return Constants.ERROR_MESSAGE_EMPTY
        }

        val client = OkHttpClient()
        val request: Request = when (method) {
            Constants.GET_OPERATION -> {
                val getUrl = Constants.GET_WEB_SERVICE_ADDRESS.toHttpUrl()
                    .newBuilder()
                    .addQueryParameter(Constants.OPERATION_ATTRIBUTE, operation)
                    .addQueryParameter(Constants.OPERATOR1_ATTRIBUTE, operator1)
                    .addQueryParameter(Constants.OPERATOR2_ATTRIBUTE, operator2)
                    .build()
                Request.Builder()
                    .url(getUrl)
                    .build()
            }
            Constants.POST_OPERATION -> {
                val postBody: RequestBody = FormBody.Builder()
                    .add(Constants.OPERATION_ATTRIBUTE, operation)
                    .add(Constants.OPERATOR1_ATTRIBUTE, operator1)
                    .add(Constants.OPERATOR2_ATTRIBUTE, operator2)
                    .build()
                Request.Builder()
                    .url(Constants.POST_WEB_SERVICE_ADDRESS)
                    .post(postBody)
                    .build()
            }
            else -> return "Error: Invalid method selected."
        }

        return try {
            val result = client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    response.body.string()
                } else {
                    "Error: ${response.code} ${response.message}"
                }
            }

            saveOperation(operator1, operator2, operation, methodName, result)
            result
        } catch (e: Exception) {
            Log.e(Constants.TAG, "OkHttp request failed: ${e.message}")
            val errorMessage = "Error: ${e.message}"
            saveOperation(operator1, operator2, operation, methodName, errorMessage)
            errorMessage
        }
    }

    private fun saveOperation(
        operator1: String,
        operator2: String,
        operation: String,
        methodName: String,
        result: String
    ) {
        val context = contextReference.get() ?: return
        try {
            OperationsDatabaseHelper(context).use { dbHelper ->
                dbHelper.insertOperation(operator1, operator2, operation, methodName, result)
            }
        } catch (e: Exception) {
            Log.e(Constants.TAG, "Failed to save operation to database: ${e.message}")
        }
    }

    protected fun onPostExecute(result: String?) {
        resultTextViewReference.get()?.text = result
    }

    companion object {
        private val EXECUTOR_SERVICE: ExecutorService = Executors.newCachedThreadPool()
        private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    }
}
