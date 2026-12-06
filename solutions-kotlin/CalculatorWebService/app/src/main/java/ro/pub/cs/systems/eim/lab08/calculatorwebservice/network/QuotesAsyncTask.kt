package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.TextView
import java.io.IOException
import java.lang.ref.WeakReference
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants

class QuotesAsyncTask(quoteTextView: TextView) {

    private val quoteTextViewReference: WeakReference<TextView> = WeakReference(quoteTextView)

    fun execute(vararg params: Int) {
        EXECUTOR_SERVICE.execute {
            val result = doInBackground(*params)
            mainHandler.post { onPostExecute(result) }
        }
    }

    protected fun doInBackground(vararg params: Int): String {
        val quoteIndex = params.firstOrNull() ?: 0
        val client = OkHttpClient()

        return try {
            fetchQuote(client, quoteIndex)
                ?: fetchQuote(client, 0)
                ?: "No quotes available"
        } catch (e: Exception) {
            Log.e(Constants.TAG, "Quotes request failed: ${e.message}")
            "Error: ${e.message}"
        }
    }

    private fun fetchQuote(client: OkHttpClient, quoteIndex: Int): String? {
        val url = "https://dummyjson.com/quotes?skip=$quoteIndex&limit=1"
        val request = Request.Builder()
            .url(url)
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("${response.code} ${response.message}")
            }
            val jsonObject = JSONObject(response.body.string())
            val quotesArray = jsonObject.getJSONArray("quotes")
            if (quotesArray.length() > 0) {
                val quote = quotesArray.getJSONObject(0)
                val quoteText = quote.getString("quote")
                val quoteAuthor = quote.getString("author")
                "\"$quoteText\"\n\n- $quoteAuthor"
            } else {
                null
            }
        }
    }

    protected fun onPostExecute(result: String?) {
        quoteTextViewReference.get()?.text = result
    }

    companion object {
        private val EXECUTOR_SERVICE: ExecutorService = Executors.newCachedThreadPool()
        private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    }
}
