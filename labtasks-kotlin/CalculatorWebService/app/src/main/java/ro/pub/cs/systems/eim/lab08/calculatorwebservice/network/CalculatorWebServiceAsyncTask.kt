package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network

import android.os.Handler
import android.os.Looper
import android.widget.TextView
import java.lang.ref.WeakReference
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CalculatorWebServiceAsyncTask(resultTextView: TextView) {

    private val resultTextViewReference: WeakReference<TextView> = WeakReference(resultTextView)

    fun execute(vararg params: String?) {
        EXECUTOR_SERVICE.execute {
            val result = doInBackground(*params)
            mainHandler.post { onPostExecute(result) }
        }
    }

    protected fun doInBackground(vararg params: String?): String? {
        val operator1 = params[0]
        val operator2 = params[1]
        val operation = params[2]
        val method = params[3]?.toInt() ?: 0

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

        return null
    }

    protected fun onPostExecute(result: String?) {
        // display the result in resultTextView using resultTextViewReference.get()
    }

    companion object {
        private val EXECUTOR_SERVICE: ExecutorService = Executors.newCachedThreadPool()
        private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    }
}
