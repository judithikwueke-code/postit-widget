package com.judith.postit.gmail

import android.accounts.Account
import android.content.Context
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

const val GMAIL_READONLY_SCOPE = "https://www.googleapis.com/auth/gmail.readonly"

data class GmailMessage(
    val id: String,
    val subject: String,
    val from: String,
    val isUnread: Boolean,
    val isStarred: Boolean
)

object GmailRepository {

    fun getSignInClient(context: Context): GoogleSignInClient {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(GMAIL_READONLY_SCOPE))
            .build()
        return GoogleSignIn.getClient(context, options)
    }

    fun getSignedInAccount(context: Context): GoogleSignInAccount? =
        GoogleSignIn.getLastSignedInAccount(context)

    fun isConnected(context: Context): Boolean {
        val account = getSignedInAccount(context) ?: return false
        return GoogleSignIn.hasPermissions(account, Scope(GMAIL_READONLY_SCOPE))
    }

    fun signOut(context: Context) {
        getSignInClient(context).signOut()
    }

    suspend fun fetchUnreadMessages(context: Context, maxResults: Int = 20): List<GmailMessage> {
        val account = getSignedInAccount(context) ?: return emptyList()
        val email = account.email ?: return emptyList()
        return withContext(Dispatchers.IO) {
            runCatching {
                val token = GoogleAuthUtil.getToken(
                    context,
                    Account(email, "com.google"),
                    "oauth2:$GMAIL_READONLY_SCOPE"
                )
                val listUrl = URL(
                    "https://gmail.googleapis.com/gmail/v1/users/me/messages?q=is:unread&maxResults=$maxResults"
                )
                val ids = fetchJson(listUrl, token).optJSONArray("messages") ?: JSONArray()
                (0 until ids.length()).mapNotNull { i ->
                    val id = ids.getJSONObject(i).optString("id")
                    fetchMessageDetail(id, token)
                }
            }.getOrElse { emptyList() }
        }
    }

    private val bulkCategoryLabels = setOf(
        "CATEGORY_PROMOTIONS",
        "CATEGORY_SOCIAL",
        "CATEGORY_UPDATES",
        "CATEGORY_FORUMS"
    )

    private val bulkSenderPatterns = listOf(
        "no-reply", "noreply", "donotreply", "do-not-reply",
        "notifications@", "newsletter", "mailer@", "alerts@", "marketing@"
    )

    private fun fetchMessageDetail(id: String, token: String): GmailMessage? {
        val url = URL(
            "https://gmail.googleapis.com/gmail/v1/users/me/messages/$id" +
                "?format=metadata&metadataHeaders=Subject&metadataHeaders=From&metadataHeaders=List-Unsubscribe"
        )
        val json = fetchJson(url, token)
        val labelIds = json.optJSONArray("labelIds") ?: JSONArray()
        val labels = (0 until labelIds.length()).map { labelIds.getString(it) }
        if (labels.any { it in bulkCategoryLabels }) return null

        val headers = json.optJSONObject("payload")?.optJSONArray("headers") ?: JSONArray()
        var subject = "(no subject)"
        var from = ""
        var hasListUnsubscribe = false
        for (i in 0 until headers.length()) {
            val header = headers.getJSONObject(i)
            when (header.optString("name")) {
                "Subject" -> subject = header.optString("value")
                "From" -> from = header.optString("value")
                "List-Unsubscribe" -> hasListUnsubscribe = true
            }
        }
        if (hasListUnsubscribe) return null
        if (bulkSenderPatterns.any { from.contains(it, ignoreCase = true) }) return null

        return GmailMessage(
            id = id,
            subject = subject,
            from = from,
            isUnread = labels.contains("UNREAD"),
            isStarred = labels.contains("STARRED")
        )
    }

    private fun fetchJson(url: URL, token: String): JSONObject {
        val connection = url.openConnection() as HttpURLConnection
        connection.setRequestProperty("Authorization", "Bearer $token")
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        val responseText = connection.inputStream.bufferedReader().use { it.readText() }
        return JSONObject(responseText)
    }
}
