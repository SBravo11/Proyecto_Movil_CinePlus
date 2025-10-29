package com.cineplus.cineplusproject.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

object SupabaseClientInstance {

    private const val SUPABASE_URL ="https://kcxdfkbzursieosbdvic.supabase.co"
    private const val SUPABASE_ANON_KEY ="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImtjeGRma2J6dXJzaWVvc2JkdmljIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjA3NzQ0OTQsImV4cCI6MjA3NjM1MDQ5NH0.Hrz9CSSthjxeSxRTEGHyXhIWdAHZ31cP0Xzmuw9moIU"

    //Cliente principal
    val client:SupabaseClient = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        install(Auth) {
            // Mantiene la sesión automáticamente
            alwaysAutoRefresh = true
        }
        install(Postgrest)
        install(Storage)
        install(Realtime)
    }
}
