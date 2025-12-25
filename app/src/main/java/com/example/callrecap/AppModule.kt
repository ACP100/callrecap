// com/example/callrecap/di/AppModule.kt
package com.example.callrecap

import android.content.Context
import com.example.callrecap.data.local.AppDatabase
import com.example.callrecap.util.CallLogReader
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = AppDatabase.getDatabase(context)

    @Provides
    @Singleton
    fun provideCallLogReader(
        @ApplicationContext context: Context
    ): CallLogReader = CallLogReader(context)
}
