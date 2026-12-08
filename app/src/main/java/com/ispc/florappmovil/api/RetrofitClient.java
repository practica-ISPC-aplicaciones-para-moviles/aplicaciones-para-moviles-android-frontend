package com.ispc.florappmovil.api;

import android.content.Context;
import com.ispc.florappmovil.BuildConfig;
import com.ispc.florappmovil.SessionManager;
import java.util.concurrent.TimeUnit;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // La IP se configura en local.properties (florapp.ip=...), no acá.
    private static final String BASE_URL = BuildConfig.BASE_URL;
    private static Retrofit retrofit = null;
    private static Context appContext = null;

    // Inicializa el contexto de aplicación para acceder a SessionManager desde el Interceptor.
    public static void init(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }
    public static Retrofit getClient() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            Interceptor authInterceptor = chain -> {
                Request originalRequest = chain.request();
                Request.Builder builder = originalRequest.newBuilder();

                // Si la petición no tiene encabezado Authorization y hay sesión activa, inyecta el token Bearer
                if (originalRequest.header("Authorization") == null && appContext != null) {
                    SessionManager session = new SessionManager(appContext);
                    if (session.haySesion()){
                        String headerToken = session.obtenerHeaderAutorizacion();
                        if (headerToken != null && !headerToken.trim().isEmpty()){
                            builder.addHeader("Authorization", headerToken);
                        }
                    }
                }
                builder.addHeader("Accept","application/json");
                return chain.proceed(builder.build());
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(authInterceptor)
                    .addInterceptor(logging)
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
    public static String getBaseUrl() {
        return BASE_URL;
    }
}
