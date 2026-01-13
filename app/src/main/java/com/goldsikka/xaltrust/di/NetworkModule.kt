package com.goldsikka.xaltrust.di

import android.util.Log
import com.goldsikka.xaltrust.data.remote.api.auth.AuthApi
import com.goldsikka.xaltrust.data.remote.api.home.PriceDiscoveryApi
import com.goldsikka.xaltrust.data.remote.api.home.PrimeLocalitiesApi
import com.goldsikka.xaltrust.data.remote.api.home.PropertyFormApi
import com.goldsikka.xaltrust.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Call
import okhttp3.ConnectionPool
import okhttp3.EventListener
import okhttp3.OkHttpClient
import okhttp3.Protocol
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            //.addConverterFactory(ScalarsConverterFactory.create())
            .build()
    }

    @Singleton
    @Provides
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .eventListener(object : EventListener() {
                override fun callStart(call: Call) {
                    Log.d("API_TIMING", "Call started")
                }

                override fun dnsStart(call: Call, domainName: String) {
                    Log.d("API_TIMING", "DNS Start")
                }

                override fun dnsEnd(call: Call, domainName: String, inetAddressList: List<InetAddress>) {
                    Log.d("API_TIMING", "DNS End")
                }

                override fun connectStart(call: Call, inetSocketAddress: InetSocketAddress, proxy: Proxy) {
                    Log.d("API_TIMING", "Connection Start")
                }

                override fun connectEnd(call: Call, inetSocketAddress: InetSocketAddress, proxy: Proxy, protocol: Protocol?) {
                    Log.d("API_TIMING", "Connection End")
                }

                override fun responseBodyEnd(call: Call, byteCount: Long) {
                    Log.d("API_TIMING", "Response Body Read Done")
                }
            })
            .build()
    }


    @Singleton
    @Provides
    fun providesCategoryAPI(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Singleton
    @Provides
    fun providesPropertyFormApi(retrofit: Retrofit): PropertyFormApi {
        return retrofit.create(PropertyFormApi::class.java)
    }

    @Singleton
    @Provides
    fun providesPriceDiscoveryApi(retrofit: Retrofit): PriceDiscoveryApi {
        return retrofit.create(PriceDiscoveryApi::class.java)
    }

    @Singleton
    @Provides
    fun providesPrimeLocalitiesApi(retrofit: Retrofit): PrimeLocalitiesApi {
        return retrofit.create(PrimeLocalitiesApi::class.java)
    }

}