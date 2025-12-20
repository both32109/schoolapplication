package com.example.schoolapplication.api

import io.realm.kotlin.mongodb.App
import io.realm.kotlin.mongodb.Credentials
import io.realm.kotlin.mongodb.User

object RealmService {
    private const val APP_ID = "YOUR_REALM_APP_ID" // Replace with your Realm App ID
    private val app: App = App.create(APP_ID)

    suspend fun loginAnon(): User {
        return app.login(Credentials.anonymous())
    }

    fun getApp(): App = app
}
