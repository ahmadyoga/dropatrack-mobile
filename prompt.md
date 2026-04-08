Progress update
UI/navigation: Home → Room flow is in place (XML + ViewBinding + NavHost + Room tabs).
Build/DI stack: Project now compiles with Hilt + KSP, Retrofit/OkHttp, Coroutines, DataStore, Supabase (postgrest + realtime), and Media3.
Key fix: Kept Kotlin at 2.2.x and Supabase at 3.3.0 to avoid the Kotlin 2.3 vs Hilt metadata incompatibility.
Next I’ll implement config + identity: load Supabase URL/anon key + API base URL from a non-committed source, and create the 12-hour expiring anonymous username in DataStore (used for created_by / added_by and presence).